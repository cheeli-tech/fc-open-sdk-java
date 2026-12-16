package com.fw199.open.examples.cainiao;

import com.fw199.open.examples.ExampleConfig;
import com.fw199.open.kernel.OpenApiClients;
import com.fw199.open.kernel.SignedForm;
import com.fw199.openapi.ApiClient;
import com.fw199.openapi.cainiao.guoguo.CainiaoGuoguoApi;
import com.fw199.openapi.model.CainiaoGuoguoCancelSendOrder200Response;
import com.fw199.openapi.model.CainiaoGuoguoCreateSendOrder200Response;
import com.fw199.openapi.model.CainiaoGuoguoCreateSendOrder200ResponseData;
import com.fw199.openapi.model.CainiaoGuoguoModifySendOrder200Response;
import com.fw199.openapi.model.CainiaoGuoguoQuerySendOrderFullDetail200Response;
import com.fw199.openapi.model.CainiaoGuoguoQuerySendOrderFullDetail200ResponseData;
import com.fw199.openapi.model.CainiaoGuoguoQuerySendServiceDetail200Response;
import com.fw199.openapi.model.CainiaoGuoguoQuerySendServiceDetail200ResponseData;
import org.junit.jupiter.api.Assumptions;
import org.junit.jupiter.api.Test;

import java.util.Collections;
import java.util.LinkedHashMap;
import java.util.Map;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;

/**
 * 菜鸟 · 裹裹（寄件）联调（IDE 可单独运行每个 {@code @Test}）。
 * <p>
 * 配置 {@code local.properties}：{@code FC_APP_ID} / {@code FC_APP_SECRET}。
 * 该 appid 需已开通权限 {@code cn_guoguo_query_send_service_detail}、{@code cn_guoguo_create_send_order}、
 * {@code cn_guoguo_query_send_order_full_detail}、{@code cn_guoguo_cancel_send_order}、{@code cn_guoguo_modify_send_order}。
 * 对照 HTTP：{@code POST /gateway/cnlink/guoguo/sendservice/detail}、{@code POST /gateway/cnlink/guoguo/sendorder/create}、
 * {@code POST /gateway/cnlink/guoguo/sendorder/detail}、
 * {@code POST /gateway/cnlink/guoguo/sendorder/cancel}、
 * {@code POST /gateway/cnlink/guoguo/sendorder/modify}
 */
public class GuoguoExamples {

    /**
     * 查询寄件服务详情（{@code GUOGUO_QUERY_SEND_SERVICE_DETAIL}）。
     * <p>
     * {@code request_data} 字段与菜鸟 SDK 实体 {@code GuoguoQuerySendServiceDetailRequest} 对齐；
     * {@code accessOption.accessCode} 由蜂巢平台填充，不用传。
     * 沙箱「当日取」要求 itemCode=3000000080。
     */
    @Test
    public void querySendServiceDetail() throws Exception {
        String appId = ExampleConfig.value("FC_APP_ID", "");
        String appSecret = ExampleConfig.value("FC_APP_SECRET", "");
        Assumptions.assumeFalse(appId.isEmpty() || appSecret.isEmpty(),
                "跳过：未配置 FC_APP_ID / FC_APP_SECRET");

        ApiClient client = OpenApiClients.create(ExampleConfig.gateway());

        // queryCondition（对应菜鸟 ServiceDetailQueryConditionDTO）
        Map<String, Object> sender = new LinkedHashMap<String, Object>();
        sender.put("name", "张三");
        sender.put("mobile", "15158888887");
//        sender.put("fullAddressDetail", "浙江省杭州市西湖区蒋村街道西溪首座B1-2小邮局");
//        sender.put("fullAddressDetail", "广西壮族自治区南宁市青秀区民族大道东段1号");
//        sender.put("fullAddressDetail", "西藏阿里地区札达县丁丁卡牧场");
        sender.put("fullAddressDetail", "浙江省杭州市余杭区西溪泊安2幢420");


        Map<String, Object> receiver = new LinkedHashMap<String, Object>();
        receiver.put("name", "李四");
        receiver.put("mobile", "15158888888");
//        receiver.put("fullAddressDetail", "浙江省杭州市西湖区蒋村街道西溪首座2单元3栋501");
//        receiver.put("fullAddressDetail", "西藏阿里地区札达县丁丁卡牧场");
//        receiver.put("fullAddressDetail", "浙江省杭州市余杭区西溪泊安2幢420");
        receiver.put("fullAddressDetail", "上海浦东新区商城路738号");

        Map<String, Object> queryCondition = new LinkedHashMap<String, Object>();
        queryCondition.put("externalUserId", "12345678");

        // 3000000040: 2小时上门件，　 3000000080: 当日件
        queryCondition.put("itemCodeList", Collections.singletonList("3000000080"));
        queryCondition.put("senderInfo", sender);
        queryCondition.put("receiverInfo", receiver);
        queryCondition.put("isDesignatedProviderId", Boolean.FALSE);

        Map<String, Object> requestBody = new LinkedHashMap<String, Object>();
        requestBody.put("queryCondition", queryCondition);
        String requestData = client.getJSON().serialize(requestBody);

        // 只放会真正 POST 的字段
        Map<String, String> biz = new LinkedHashMap<String, String>();
        biz.put("request_data", requestData);
        Map<String, String> form = SignedForm.build(appId, appSecret, biz);

        CainiaoGuoguoApi api = new CainiaoGuoguoApi(client);
        // 参数顺序：appid, sign, timestamp, requestData
        CainiaoGuoguoQuerySendServiceDetail200Response resp = api.cainiaoGuoguoQuerySendServiceDetail(
                form.get("appid"),
                form.get("sign"),
                form.get("timestamp"),
                requestData);

        assertNotNull(resp);
        assertEquals(Integer.valueOf(0), resp.getCode(),
                "message=" + resp.getMessage() + " trace_id=" + resp.getTraceId() + hint(resp.getCode()));
        CainiaoGuoguoQuerySendServiceDetail200ResponseData data = resp.getData();
        assertNotNull(data);
        int size = data.getAvailableServiceItemList() == null ? 0 : data.getAvailableServiceItemList().size();
        System.out.println("querySendServiceDetail ok: availableServiceItemList=" + size);
        System.out.println("querySendServiceDetail raw: " + client.getJSON().serialize(resp));
    }

    /** 失败时按网关错误码给出可能原因（code=3 是参数/JSON 问题，与权限、沙箱无关）。 */
    private static String hint(Integer code) {
        if (code == null) {
            return "";
        }
        switch (code) {
            case 3:
                return "（code=3：request_data 不是合法 JSON 或缺必填项；注意数字字段不要用 String，如 orderId/itemId）";
            case 103:
            case 104:
                return "（code=" + code + "：appid 未开通该接口权限，需在管理端开通）";
            case 2:
                return "（code=2：上游菜鸟返回业务错误，message 里是 statusCode:statusMessage；"
                        + "沙箱“回传接口没有点击开始回传”/“执行任务不存在”需在菜鸟 Link 控制台配置）";
            case 1:
                return "（code=1：调用菜鸟 Link 失败/响应无法解析，详见 message）";
            default:
                return "";
        }
    }

    /** 创建订单（供 createSendOrder 与 cancelSendOrder 复用；沙箱取消订单要求 orderId 来自同一轮创建的返回）。 */
    private static CainiaoGuoguoCreateSendOrder200Response createOrder(ApiClient client, String appId, String appSecret)
            throws Exception {
        // senderInfo / receiverInfo（对应菜鸟 CustomInfoDTO，省市区字段可选）
        Map<String, Object> sender = new LinkedHashMap<String, Object>();
        sender.put("name", "张三");
        sender.put("mobile", "15158888888");
        sender.put("fullAddressDetail", "浙江省杭州市西湖区蒋村街道西溪首座B1-2小邮局");
        sender.put("provinceName", "浙江省");
        sender.put("cityName", "杭州市");
        sender.put("areaName", "西湖区");
        sender.put("address", "蒋村街道西溪首座B1-2小邮局");

        Map<String, Object> receiver = new LinkedHashMap<String, Object>();
        receiver.put("name", "李四");
        receiver.put("mobile", "15158888888");
        receiver.put("fullAddressDetail", "浙江省杭州市西湖区蒋村街道西溪首座2单元3栋501");
        receiver.put("provinceName", "浙江省");
        receiver.put("cityName", "杭州市");
        receiver.put("areaName", "西湖区");
        receiver.put("address", "蒋村街道西溪首座2单元3栋501");

        // outOrderInfoList 必填；outOrderId 必填且列表内不可重复（菜鸟侧幂等键）
        Map<String, Object> outOrder = new LinkedHashMap<String, Object>();
        outOrder.put("outOrderId", "ITEM" + System.currentTimeMillis());
        outOrder.put("itemTitle", "衣服");
        outOrder.put("itemType", "CLOTHES");
        outOrder.put("weight", 1.0); // kg，落库时转克

        // request（对应菜鸟 CreateOrderRequestDTO）
        Map<String, Object> request = new LinkedHashMap<String, Object>();
        //  externalUserId也用手机号
        request.put("externalUserId", "15158888888");
        request.put("externalUserMobile", "15158888888");
        // 3000000040: 2小时上门件，　 3000000080: 当日件
        request.put("itemId", 3000000080L);
        request.put("itemVersion", 2);
        request.put("senderInfo", sender);
        request.put("receiverInfo", receiver);
        request.put("timeType", 1);
        request.put("outOrderInfoList", Collections.singletonList(outOrder));
        request.put("userRemark", "蜂巢开放平台联调");

        Map<String, Object> requestBody = new LinkedHashMap<String, Object>();
        // 蜂巢扩展：用户侧单号 + 申报重量/体积；首重续重估价由平台调运力查询回填，不要手填
        requestBody.put("out_order_no", "USER" + System.currentTimeMillis());
        requestBody.put("item_weight", 1000);
        requestBody.put("item_volume", 0);
        requestBody.put("request", request);
        String requestData = client.getJSON().serialize(requestBody);

        Map<String, String> biz = new LinkedHashMap<String, String>();
        biz.put("request_data", requestData);
        Map<String, String> form = SignedForm.build(appId, appSecret, biz);

        CainiaoGuoguoApi api = new CainiaoGuoguoApi(client);
        // 参数顺序：appid, sign, timestamp, requestData
        CainiaoGuoguoCreateSendOrder200Response resp = api.cainiaoGuoguoCreateSendOrder(
                form.get("appid"),
                form.get("sign"),
                form.get("timestamp"),
                requestData);
        return resp;
    }

    /**
     * 创建上门取件订单（{@code GUOGUO_CREATE_SEND_ORDER}）。
     * <p>
     * {@code request_data} 字段与菜鸟 SDK 实体 {@code GuoguoCreateSendOrderRequest} 对齐（业务参数在 {@code request} 下）；
     * {@code accessOption.accessCode} 由蜂巢平台填充，不用传。
     * {@code itemId}/{@code itemVersion} 取自「查询寄件服务详情」返回的 code/version；沙箱「当日取」为 3000000080。
     * 蜂巢扩展只需 {@code out_order_no}/{@code item_weight}/{@code item_volume}；首重续重由平台回填。
     * 注意：成功会真实创建（沙箱）订单并扣费。
     */
    @Test
    public void createSendOrder() throws Exception {
        String appId = ExampleConfig.value("FC_APP_ID", "");
        String appSecret = ExampleConfig.value("FC_APP_SECRET", "");
        Assumptions.assumeFalse(appId.isEmpty() || appSecret.isEmpty(),
                "跳过：未配置 FC_APP_ID / FC_APP_SECRET");

        ApiClient client = OpenApiClients.create(ExampleConfig.gateway());

        CainiaoGuoguoCreateSendOrder200Response resp = createOrder(client, appId, appSecret);

        assertNotNull(resp);
        assertEquals(Integer.valueOf(0), resp.getCode(),
                "message=" + resp.getMessage() + " trace_id=" + resp.getTraceId() + hint(resp.getCode()));
        CainiaoGuoguoCreateSendOrder200ResponseData data = resp.getData();
        assertNotNull(data);
        System.out.println("createSendOrder ok: orderId=" + data.getOrderId()
                + " gotCode=" + data.getGotCode() + " mailNo=" + data.getMailNo());
        System.out.println("createSendOrder raw: " + client.getJSON().serialize(resp));

        // 接口输出： {"code":0,"data":{"checkPackageCode":"6856","cnAccountId":"1355920007","cpCode":"HTKY","externalUserId":"","gotCode":"","mailNo":"JT3187836650587","orderId":24040950026920700,"fc_order_no":"FC20261215173950656797","out_order_no":"USER1797327590080"},"message":"ok","trace_id":"02425e54-c18c-4d4c-878b-07c6e4d218c4"}

    }

    /**
     * 查询寄件订单完整详情（{@code GUOGUO_QUERY_SEND_ORDER_FULL_DETAIL}）。
     * <p>
     * {@code request_data} 字段与菜鸟实体对齐（业务参数在 {@code request} 下）；
     * {@code accessOption.accessCode} 由蜂巢平台填充，不用传。
     * {@code cnAccountId} / {@code orderId} 取自「创建上门取件订单」的返回；
     * 可在 {@code local.properties} 配置 {@code GUOGUO_CN_ACCOUNT_ID} / {@code GUOGUO_ORDER_ID} 覆盖默认值。
     */
    @Test
    public void querySendOrderFullDetail() throws Exception {
        String appId = ExampleConfig.value("FC_APP_ID", "");
        String appSecret = ExampleConfig.value("FC_APP_SECRET", "");
        Assumptions.assumeFalse(appId.isEmpty() || appSecret.isEmpty(),
                "跳过：未配置 FC_APP_ID / FC_APP_SECRET");
        // 默认值取自沙箱「创建订单」回调中的 accountId / orderId
        String cnAccountId = ExampleConfig.value("GUOGUO_CN_ACCOUNT_ID", "4083728447896");
        long orderId = Long.parseLong(ExampleConfig.value("GUOGUO_ORDER_ID", "24040920028920700"));

        ApiClient client = OpenApiClients.create(ExampleConfig.gateway());

        // request（对应菜鸟查询订单详情的 request）
        Map<String, Object> request = new LinkedHashMap<String, Object>();
        request.put("cnAccountId", cnAccountId);
        request.put("orderId", orderId);
        request.put("needLogisticsDetail", Boolean.TRUE);
        request.put("needPayParam", Boolean.FALSE);

        Map<String, Object> requestBody = new LinkedHashMap<String, Object>();
        requestBody.put("request", request);
        String requestData = client.getJSON().serialize(requestBody);

        Map<String, String> biz = new LinkedHashMap<String, String>();
        biz.put("request_data", requestData);
        Map<String, String> form = SignedForm.build(appId, appSecret, biz);

        CainiaoGuoguoApi api = new CainiaoGuoguoApi(client);
        // 参数顺序：appid, sign, timestamp, requestData
        CainiaoGuoguoQuerySendOrderFullDetail200Response resp = api.cainiaoGuoguoQuerySendOrderFullDetail(
                form.get("appid"),
                form.get("sign"),
                form.get("timestamp"),
                requestData);

        assertNotNull(resp);
        assertEquals(Integer.valueOf(0), resp.getCode(),
                "message=" + resp.getMessage() + " trace_id=" + resp.getTraceId() + hint(resp.getCode()));
        CainiaoGuoguoQuerySendOrderFullDetail200ResponseData data = resp.getData();
        assertNotNull(data);
        System.out.println("querySendOrderFullDetail ok: status=" + data.getOrderStatusCode()
                + "/" + data.getOrderStatusDesc() + " gotCode=" + data.getGotCode());
        System.out.println("querySendOrderFullDetail raw: " + client.getJSON().serialize(resp));

//  查询结果      querySendOrderFullDetail raw: {"code":0,"data":{"appointGotEndTime":"","appointGotStartTime":"","courierInfo":{"name":"Stark","phone":"18530810313"},"expectGotDate":"2026-12-15 20:00:00","externalUserId":"1355920007","externalUserMobile":"","orderStatusCode":"40","orderStatusDesc":"已完结","packageInfo":{"cpCode":"HTKY","cpName":"极兔速递","latestLogisticsDetail":{"description":"快件已签收，感谢使用菜鸟裹裹","status":"SIGN","updateTime":"2026-12-15 16:36:06"},"logisticsDetailUrl":"https://page.cainiao.com/guoguo/app-myexpress-taobao/express-detail.html?mailNo\u003dJT3187836650576\u0026cpCode\u003dHTKY\u0026auth\u003d153324903","mailNo":"JT3187836650576"},"payInfo":{"totalPrice":647,"weight":2000},"receiverInfo":{"fullAddressDetail":"浙江省杭州市西湖区蒋村街道西溪首座2单元3栋501","mobile":"15158888888","name":"李四"},"senderInfo":{"fullAddressDetail":"浙江省杭州市西湖区蒋村街道西溪首座B1-2小邮局","mobile":"15158888888","name":"张三"}},"message":"ok","trace_id":"13ec1037-c38f-49b5-9e9c-6c66b3b0b4cf"}
// 提取的物流详情页：https://page.cainiao.com/guoguo/app-myexpress-taobao/express-detail.html?mailNo=JT3187836650576&cpCode=HTKY&auth=153324903
    }

    /**
     * 取消上门寄件订单（{@code GUOGUO_CANCEL_SEND_ORDER}）。
     * <p>
     * {@code request_data} 字段与菜鸟实体对齐（业务参数在 {@code request} 下）；
     * {@code accessOption.accessCode} 由蜂巢平台填充，不用传。
     * 成功时 {@code data} 为空对象；失败看 {@code message}。
     * 与安全付无关。
     * <p>
     * 注意：成功会真实取消订单且不可重复取消。沙箱要求取消的 orderId 来自同一轮创建订单的返回：
     * 先运行 {@code createSendOrder}，再把 orderId / cnAccountId 配到 {@code local.properties}
     * （{@code GUOGUO_ORDER_ID} / {@code GUOGUO_CN_ACCOUNT_ID}）。
     */
    @Test
    public void cancelSendOrder() throws Exception {
        String appId = ExampleConfig.value("FC_APP_ID", "");
        String appSecret = ExampleConfig.value("FC_APP_SECRET", "");
        Assumptions.assumeFalse(appId.isEmpty() || appSecret.isEmpty(),
                "跳过：未配置 FC_APP_ID / FC_APP_SECRET");
        ApiClient client = OpenApiClients.create(ExampleConfig.gateway());

        // 沙箱校验：取消的 orderId 必须来自同一轮「创建订单」返回（否则报 B0002“来自前例校验失败”）。
        // 请先跑 createSendOrder，把返回的 orderId / cnAccountId 配到 local.properties 的
        // GUOGUO_ORDER_ID / GUOGUO_CN_ACCOUNT_ID；这里的默认值只是沙箱示例。
        String cnAccountId = ExampleConfig.value("GUOGUO_CN_ACCOUNT_ID", "2395558543694");
        // orderId 在上游是 Long，请求里必须按数字发，不要用 String
        long orderId = Long.parseLong(ExampleConfig.value("GUOGUO_ORDER_ID", "22222222168342"));

        // request（对应菜鸟取消订单的 request）
        Map<String, Object> request = new LinkedHashMap<String, Object>();
        request.put("cnAccountId", cnAccountId);
        request.put("orderId", orderId);
        request.put("reasonCode", "-1");
        request.put("reasonDesc", "地址填写错误了");

        Map<String, Object> requestBody = new LinkedHashMap<String, Object>();
        requestBody.put("request", request);
        String requestData = client.getJSON().serialize(requestBody);

        Map<String, String> biz = new LinkedHashMap<String, String>();
        biz.put("request_data", requestData);
        Map<String, String> form = SignedForm.build(appId, appSecret, biz);

        CainiaoGuoguoApi api = new CainiaoGuoguoApi(client);
        // 参数顺序：appid, sign, timestamp, requestData
        CainiaoGuoguoCancelSendOrder200Response resp = api.cainiaoGuoguoCancelSendOrder(
                form.get("appid"),
                form.get("sign"),
                form.get("timestamp"),
                requestData);

        assertNotNull(resp);
        assertEquals(Integer.valueOf(0), resp.getCode(),
                "message=" + resp.getMessage() + " trace_id=" + resp.getTraceId() + hint(resp.getCode()));
        System.out.println("cancelSendOrder ok: orderId=" + orderId);
        System.out.println("cancelSendOrder raw: " + client.getJSON().serialize(resp));
    }

    /**
     * 修改上门取件订单（{@code GUOGUO_MODIFY_SEND_ORDER}）。
     * <p>
     * {@code request_data} 字段与菜鸟实体对齐（业务参数在 {@code request} 下）；
     * {@code accessOption.accessCode} 由蜂巢平台填充，不用传。
     * 沙箱要求 orderId 来自同一轮创建订单的返回：先运行 {@code createSendOrder}，再把 orderId / cnAccountId 配到
     * {@code local.properties}（{@code GUOGUO_ORDER_ID} / {@code GUOGUO_CN_ACCOUNT_ID}）。
     * 传 receiverInfo / senderInfo 时，name、mobile、provinceName、cityName、areaName、address 必填。
     */
    @Test
    public void modifySendOrder() throws Exception {
        String appId = ExampleConfig.value("FC_APP_ID", "");
        String appSecret = ExampleConfig.value("FC_APP_SECRET", "");
        Assumptions.assumeFalse(appId.isEmpty() || appSecret.isEmpty(),
                "跳过：未配置 FC_APP_ID / FC_APP_SECRET");
        String cnAccountId = ExampleConfig.value("GUOGUO_CN_ACCOUNT_ID", "7907667552785");
        // orderId 在上游是 Long，请求里按数字发
        long orderId = Long.parseLong(ExampleConfig.value("GUOGUO_ORDER_ID", "22222222622641"));

        ApiClient client = OpenApiClients.create(ExampleConfig.gateway());

        // receiverInfo（对应菜鸟修改订单的 CustomInfoDTO）
        Map<String, Object> receiver = new LinkedHashMap<String, Object>();
        receiver.put("name", "李四");
        receiver.put("mobile", "15158888888");
        receiver.put("fullAddressDetail", "浙江省杭州市西湖区蒋村街道西溪首座2单元3栋501");
        receiver.put("provinceName", "浙江省");
        receiver.put("cityName", "杭州市");
        receiver.put("areaName", "西湖区");
        receiver.put("address", "蒋村街道西溪首座2单元3栋501");

        // request（对应菜鸟 ModifyOrderRequestDTO）
        Map<String, Object> request = new LinkedHashMap<String, Object>();
        request.put("cnAccountId", cnAccountId);
        request.put("orderId", orderId);
        request.put("operatorType", 1);
        request.put("externalUserId", "12345678");
        request.put("userRemark", "要爬楼");
        request.put("receiverInfo", receiver);

        Map<String, Object> requestBody = new LinkedHashMap<String, Object>();
        requestBody.put("request", request);
        String requestData = client.getJSON().serialize(requestBody);

        Map<String, String> biz = new LinkedHashMap<String, String>();
        biz.put("request_data", requestData);
        Map<String, String> form = SignedForm.build(appId, appSecret, biz);

        CainiaoGuoguoApi api = new CainiaoGuoguoApi(client);
        // 参数顺序：appid, sign, timestamp, requestData
        CainiaoGuoguoModifySendOrder200Response resp = api.cainiaoGuoguoModifySendOrder(
                form.get("appid"),
                form.get("sign"),
                form.get("timestamp"),
                requestData);

        assertNotNull(resp);
        assertEquals(Integer.valueOf(0), resp.getCode(),
                "message=" + resp.getMessage() + " trace_id=" + resp.getTraceId() + hint(resp.getCode()));
        System.out.println("modifySendOrder ok: orderId=" + orderId);
        System.out.println("modifySendOrder raw: " + client.getJSON().serialize(resp));
    }
}
