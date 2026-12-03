/**
 * 蜂巢开放平台 HTTP 签名 + 请求示例（Node 18+，原生 fetch，无第三方依赖）。
 *
 * 环境变量：FC_APP_ID、FC_APP_SECRET；可选 FC_SYSID / FC_SHOP_CODE / FC_SHOP_NAME / FC_STATE_ID
 *
 * 运行：npx --yes tsx sign-and-request.ts
 */

import { createHash } from "node:crypto";

const GATEWAY = "https://kf.fw199.com/gateway";

function env(name: string): string {
  const v = process.env[name];
  if (!v?.trim()) {
    throw new Error(`请设置环境变量 ${name}`);
  }
  return v;
}

function envOr(name: string, def: string): string {
  const v = process.env[name];
  return v && v.length > 0 ? v : def;
}

/**
 * 签名：参数名排序后拼接 secret + key + value + ... + secret，再 MD5 小写十六进制。
 * 跳过 sign / sign_type；参数值不做 trim。
 */
export function sign(params: Record<string, string>, appSecret: string): string {
  const keys = Object.keys(params).sort();
  let query = appSecret;
  for (const key of keys) {
    if (key === "sign" || key === "sign_type") continue;
    query += key + params[key];
  }
  query += appSecret;
  return createHash("md5").update(query, "utf8").digest("hex");
}

/** 组装公共参数并签名，与 SDK SignedForm.build 一致。 */
export function buildSignedForm(
  appId: string,
  appSecret: string,
  bizParams: Record<string, string | undefined | null> = {},
): Record<string, string> {
  const form: Record<string, string> = {};
  for (const [key, value] of Object.entries(bizParams)) {
    if (value == null) continue;
    if (key === "sign" || key === "sign_type" || key === "appid" || key === "timestamp") {
      continue;
    }
    form[key] = value;
  }
  form.appid = appId;
  form.timestamp = String(Math.floor(Date.now() / 1000));
  form.sign = sign(form, appSecret);
  return form;
}

async function postForm(url: string, form: Record<string, string>): Promise<string> {
  const body = new URLSearchParams(form).toString();
  const res = await fetch(url, {
    method: "POST",
    headers: {
      "Content-Type": "application/x-www-form-urlencoded; charset=UTF-8",
    },
    body,
  });
  const text = await res.text();
  console.log(`HTTP ${res.status}`);
  return text;
}

async function main() {
  const appId = env("FC_APP_ID");
  const appSecret = env("FC_APP_SECRET");

  const biz: Record<string, string | undefined> = {
    sysid: envOr("FC_SYSID", "301"),
    shop_code: process.env.FC_SHOP_CODE,
    shop_name: process.env.FC_SHOP_NAME,
    state_id: process.env.FC_STATE_ID,
  };

  const form = buildSignedForm(appId, appSecret, biz);
  const body = await postForm(`${GATEWAY}/partner/getshopinfo`, form);
  console.log(body);
}

main().catch((err) => {
  console.error(err);
  process.exit(1);
});
