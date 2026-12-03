#!/usr/bin/env python3
# -*- coding: utf-8 -*-
"""
蜂巢开放平台 HTTP 签名 + 请求示例（Python 3.8+，标准库即可）。

环境变量：FC_APP_ID、FC_APP_SECRET；可选 FC_SYSID / FC_SHOP_CODE / FC_SHOP_NAME / FC_STATE_ID

运行：python3 sign_and_request.py
"""

from __future__ import annotations

import hashlib
import os
import sys
import time
import urllib.error
import urllib.parse
import urllib.request
from typing import Dict, Mapping, MutableMapping, Optional

GATEWAY = "https://kf.fw199.com/gateway"


def env(name: str) -> str:
    value = os.environ.get(name)
    if not value or not value.strip():
        raise SystemExit(f"请设置环境变量 {name}")
    return value


def env_or(name: str, default: str) -> str:
    value = os.environ.get(name)
    return value if value else default


def sign(params: Mapping[str, str], app_secret: str) -> str:
    """参数名排序后拼接 secret + key + value + ... + secret，再 MD5 小写十六进制。

    跳过 sign / sign_type；参数值不做 trim。
    """
    keys = sorted(params.keys())
    parts = [app_secret]
    for key in keys:
        if key in ("sign", "sign_type"):
            continue
        parts.append(key)
        parts.append(params[key])
    parts.append(app_secret)
    return hashlib.md5("".join(parts).encode("utf-8")).hexdigest()


def build_signed_form(
    app_id: str,
    app_secret: str,
    biz_params: Optional[Mapping[str, Optional[str]]] = None,
) -> Dict[str, str]:
    """组装公共参数并签名，与 SDK SignedForm.build 一致。"""
    form: Dict[str, str] = {}
    if biz_params:
        for key, value in biz_params.items():
            if value is None:
                continue
            if key in ("sign", "sign_type", "appid", "timestamp"):
                continue
            form[key] = value
    form["appid"] = app_id
    form["timestamp"] = str(int(time.time()))
    form["sign"] = sign(form, app_secret)
    return form


def post_form(url: str, form: MutableMapping[str, str]) -> str:
    data = urllib.parse.urlencode(form).encode("utf-8")
    req = urllib.request.Request(
        url,
        data=data,
        method="POST",
        headers={"Content-Type": "application/x-www-form-urlencoded; charset=UTF-8"},
    )
    try:
        with urllib.request.urlopen(req, timeout=30) as resp:
            body = resp.read().decode("utf-8")
            print(f"HTTP {resp.status}")
            return body
    except urllib.error.HTTPError as e:
        body = e.read().decode("utf-8", errors="replace")
        print(f"HTTP {e.code}", file=sys.stderr)
        return body


def main() -> None:
    app_id = env("FC_APP_ID")
    app_secret = env("FC_APP_SECRET")

    biz: Dict[str, Optional[str]] = {
        "sysid": env_or("FC_SYSID", "301"),
        "shop_code": os.environ.get("FC_SHOP_CODE") or None,
        "shop_name": os.environ.get("FC_SHOP_NAME") or None,
        "state_id": os.environ.get("FC_STATE_ID") or None,
    }
    # 去掉空字符串，避免签了却不传
    biz = {k: v for k, v in biz.items() if v}

    form = build_signed_form(app_id, app_secret, biz)
    print(post_form(f"{GATEWAY}/partner/getshopinfo", form))


if __name__ == "__main__":
    main()
