<?php
/**
 * 蜂巢开放平台 HTTP 签名 + 请求示例（PHP 7.4+，需 openssl / curl）。
 *
 * 环境变量：FC_APP_ID、FC_APP_SECRET；可选 FC_SYSID / FC_SHOP_CODE / FC_SHOP_NAME / FC_STATE_ID
 *
 * 运行：php sign_and_request.php
 */

declare(strict_types=1);

const GATEWAY = 'https://kf.fw199.com/gateway';

function env(string $name): string
{
    $v = getenv($name);
    if ($v === false || trim($v) === '') {
        throw new InvalidArgumentException("请设置环境变量 {$name}");
    }
    return $v;
}

function env_or(string $name, string $default): string
{
    $v = getenv($name);
    return ($v === false || $v === '') ? $default : $v;
}

/**
 * 签名：参数名排序后拼接 secret + key + value + ... + secret，再 MD5 小写十六进制。
 * 跳过 sign / sign_type；参数值不做 trim。
 *
 * @param array<string, string> $params
 */
function fc_sign(array $params, string $appSecret): string
{
    $keys = array_keys($params);
    sort($keys, SORT_STRING);
    $query = $appSecret;
    foreach ($keys as $key) {
        if ($key === 'sign' || $key === 'sign_type') {
            continue;
        }
        $query .= $key . $params[$key];
    }
    $query .= $appSecret;
    return md5($query);
}

/**
 * 组装公共参数并签名，与 SDK SignedForm.build 一致。
 *
 * @param array<string, string|null> $bizParams
 * @return array<string, string>
 */
function build_signed_form(string $appId, string $appSecret, array $bizParams = []): array
{
    $form = [];
    foreach ($bizParams as $key => $value) {
        if ($value === null) {
            continue;
        }
        if (in_array($key, ['sign', 'sign_type', 'appid', 'timestamp'], true)) {
            continue;
        }
        $form[$key] = $value;
    }
    $form['appid'] = $appId;
    $form['timestamp'] = (string) time();
    $form['sign'] = fc_sign($form, $appSecret);
    return $form;
}

/** @param array<string, string> $form */
function post_form(string $url, array $form): string
{
    $ch = curl_init($url);
    if ($ch === false) {
        throw new RuntimeException('curl_init failed');
    }
    curl_setopt_array($ch, [
        CURLOPT_POST => true,
        CURLOPT_POSTFIELDS => http_build_query($form, '', '&', PHP_QUERY_RFC3986),
        CURLOPT_RETURNTRANSFER => true,
        CURLOPT_HTTPHEADER => [
            'Content-Type: application/x-www-form-urlencoded; charset=UTF-8',
        ],
        CURLOPT_CONNECTTIMEOUT => 15,
        CURLOPT_TIMEOUT => 30,
    ]);
    $body = curl_exec($ch);
    $status = (int) curl_getinfo($ch, CURLINFO_HTTP_CODE);
    if ($body === false) {
        $err = curl_error($ch);
        curl_close($ch);
        throw new RuntimeException('请求失败: ' . $err);
    }
    curl_close($ch);
    echo "HTTP {$status}\n";
    return $body;
}

$appId = env('FC_APP_ID');
$appSecret = env('FC_APP_SECRET');

$biz = [
    'sysid' => env_or('FC_SYSID', '301'),
];
foreach (['shop_code' => 'FC_SHOP_CODE', 'shop_name' => 'FC_SHOP_NAME', 'state_id' => 'FC_STATE_ID'] as $field => $envName) {
    $v = getenv($envName);
    if ($v !== false && $v !== '') {
        $biz[$field] = $v;
    }
}

$form = build_signed_form($appId, $appSecret, $biz);
echo post_form(GATEWAY . '/partner/getshopinfo', $form) . "\n";
