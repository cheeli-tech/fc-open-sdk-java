// 蜂巢开放平台 HTTP 签名 + 请求示例（Go 1.21+，标准库即可）。
//
// 环境变量：FC_APP_ID、FC_APP_SECRET；可选 FC_SYSID / FC_SHOP_CODE / FC_SHOP_NAME / FC_STATE_ID
//
// 运行：go run .
package main

import (
	"crypto/md5"
	"encoding/hex"
	"fmt"
	"io"
	"net/http"
	"net/url"
	"os"
	"sort"
	"strconv"
	"strings"
	"time"
)

const gateway = "https://kf.fw199.com/gateway"

func env(name string) (string, error) {
	v := strings.TrimSpace(os.Getenv(name))
	if v == "" {
		return "", fmt.Errorf("请设置环境变量 %s", name)
	}
	return v, nil
}

func envOr(name, def string) string {
	if v := os.Getenv(name); v != "" {
		return v
	}
	return def
}

// Sign 参数名排序后拼接 secret+key+value+...+secret，再 MD5 小写十六进制。
// 跳过 sign / sign_type；参数值不做 trim。
func Sign(params map[string]string, appSecret string) string {
	keys := make([]string, 0, len(params))
	for k := range params {
		keys = append(keys, k)
	}
	sort.Strings(keys)

	var b strings.Builder
	b.WriteString(appSecret)
	for _, key := range keys {
		if key == "sign" || key == "sign_type" {
			continue
		}
		b.WriteString(key)
		b.WriteString(params[key])
	}
	b.WriteString(appSecret)

	sum := md5.Sum([]byte(b.String()))
	return hex.EncodeToString(sum[:])
}

// BuildSignedForm 组装公共参数并签名，与 SDK SignedForm.build 一致。
func BuildSignedForm(appID, appSecret string, bizParams map[string]string) map[string]string {
	form := make(map[string]string, len(bizParams)+3)
	for k, v := range bizParams {
		if k == "sign" || k == "sign_type" || k == "appid" || k == "timestamp" {
			continue
		}
		form[k] = v
	}
	form["appid"] = appID
	form["timestamp"] = strconv.FormatInt(time.Now().Unix(), 10)
	form["sign"] = Sign(form, appSecret)
	return form
}

func postForm(endpoint string, form map[string]string) (string, int, error) {
	values := url.Values{}
	for k, v := range form {
		values.Set(k, v)
	}
	req, err := http.NewRequest(http.MethodPost, endpoint, strings.NewReader(values.Encode()))
	if err != nil {
		return "", 0, err
	}
	req.Header.Set("Content-Type", "application/x-www-form-urlencoded; charset=UTF-8")

	client := &http.Client{Timeout: 30 * time.Second}
	resp, err := client.Do(req)
	if err != nil {
		return "", 0, err
	}
	defer resp.Body.Close()

	body, err := io.ReadAll(resp.Body)
	if err != nil {
		return "", resp.StatusCode, err
	}
	return string(body), resp.StatusCode, nil
}

func main() {
	appID, err := env("FC_APP_ID")
	if err != nil {
		fatal(err)
	}
	appSecret, err := env("FC_APP_SECRET")
	if err != nil {
		fatal(err)
	}

	biz := map[string]string{
		"sysid": envOr("FC_SYSID", "301"),
	}
	for _, pair := range [][2]string{
		{"shop_code", "FC_SHOP_CODE"},
		{"shop_name", "FC_SHOP_NAME"},
		{"state_id", "FC_STATE_ID"},
	} {
		if v := os.Getenv(pair[1]); v != "" {
			biz[pair[0]] = v
		}
	}

	form := BuildSignedForm(appID, appSecret, biz)
	body, status, err := postForm(gateway+"/partner/getshopinfo", form)
	if err != nil {
		fatal(err)
	}
	fmt.Printf("HTTP %d\n%s\n", status, body)
}

func fatal(err error) {
	fmt.Fprintln(os.Stderr, err)
	os.Exit(1)
}
