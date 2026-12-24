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
import com.fw199.openapi.model.CainiaoGuoguoQuerySendOrderList200Response;
import com.fw199.openapi.model.CainiaoGuoguoQuerySendOrderList200ResponseData;
import com.fw199.openapi.model.CainiaoGuoguoQuerySendServiceDetail200Response;
import com.fw199.openapi.model.CainiaoGuoguoQuerySendServiceDetail200ResponseData;
import com.fw199.openapi.model.CainiaoGuoguoRepaySendOrder200Response;
import com.fw199.openapi.model.CainiaoGuoguoRepaySendOrder200ResponseData;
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
 * {@code cn_guoguo_query_send_order_full_detail}、{@code cn_guoguo_query_send_order_list}、
 * {@code cn_guoguo_repay_send_order}、{@code cn_guoguo_cancel_send_order}、{@code cn_guoguo_modify_send_order}。
 * 对照 HTTP：{@code POST /gateway/cnlink/guoguo/sendservice/detail}、{@code POST /gateway/cnlink/guoguo/sendorder/create}、
 * {@code POST /gateway/cnlink/guoguo/sendorder/detail}、{@code POST /gateway/cnlink/guoguo/sendorder/list}、
 * {@code POST /gateway/cnlink/guoguo/sendorder/repay}、{@code POST /gateway/cnlink/guoguo/sendorder/cancel}、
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

        // 返回：
        // {"code":0,"data":{"availableServiceItemList":[{"billingTemplateByCpList":[{"continuedHeavy":1000,"continuedHeavyPrice":127,"cpCode":"NORMAL","multiStartPrice":[],"startPrice":540,"startWeight":1000}],"code":"3000000080","ladderFeeModel":[],"multiWeightLadderBillingTemplateDTOS":[],"suppoortCpList":[],"supportReceiveAddress":"上海浦东新区商城路738号","tdTimeSelect":{"appointTimes":[{"date":"2026-12-17","dateSelectable":false,"full":false,"timeList":[{"endTime":"23:59","selectable":true,"startTime":"09:00"}],"title":"今天"},{"date":"2026-12-18","dateSelectable":false,"full":false,"timeList":[{"endTime":"23:59","selectable":true,"startTime":"09:00"}],"title":"明天"},{"date":"2026-12-19","dateSelectable":false,"full":false,"timeList":[{"endTime":"23:59","selectable":true,"startTime":"09:00"}],"title":"后天"}],"realTime":{"deliveryServiceId":0,"name":"裹裹异业合作版","selectable":true}},"title":"裹裹异业合作版","version":1}]},"message":"ok","trace_id":"9c857fbd-091c-4114-b933-86a0f48151c0"}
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
        sender.put("mobile", "15158888887");
        sender.put("fullAddressDetail", "浙江省杭州市余杭区西溪泊安2幢420");
        sender.put("provinceName", "浙江省");
        sender.put("cityName", "杭州市");
        sender.put("areaName", "西湖区");
        sender.put("address", "西溪泊安2幢420");

        Map<String, Object> receiver = new LinkedHashMap<String, Object>();
        receiver.put("name", "李四");
        receiver.put("mobile", "15158888888");
        receiver.put("fullAddressDetail", "上海浦东新区商城路738号");
        receiver.put("provinceName", "上海市");
        receiver.put("cityName", "上海市");
        receiver.put("areaName", "浦东新区");
        receiver.put("address", "商城路738号");

        // 对齐菜鸟：outOrderInfoList 为集合；蜂巢一次只提交 1 条，outOrderId 同 appid 唯一
        Map<String, Object> outOrder = new LinkedHashMap<String, Object>();
        outOrder.put("outOrderId", "ITEM" + System.currentTimeMillis());
//        物品类型：COMMODITY(日用品),DIGITAL(数码产品), CLOTHES(衣物), FOOD(食品), FILE(文件), OTHER(其他)
        outOrder.put("itemTitle", "衣服");
        outOrder.put("itemType", "CLOTHES");
        outOrder.put("weight", 1.0); // kg，落库时转克

        // request
        Map<String, Object> request = new LinkedHashMap<String, Object>();
        //  externalUserId也用手机号
        request.put("externalUserId", "15158888888");
        request.put("externalUserMobile", "15158888888");
        // 3000000040: 2小时上门件，　 3000000080: 当日件
        request.put("itemId", 3000000080L);
        //  itemVersion要根据查询运力结果返回的值传入
        request.put("itemVersion", 2);
        request.put("senderInfo", sender);
        request.put("receiverInfo", receiver);
        // 时效类型：1-实时单，2-预约单
        request.put("timeType", 1);
        request.put("outOrderInfoList", Collections.singletonList(outOrder));
        // 只能填备注编码 1-21，多个用英文逗号分隔；13 放家门口，14 别打电话
        request.put("userRemark", "13,14");

        Map<String, Object> requestBody = new LinkedHashMap<String, Object>();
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
     * {@code request_data} 业务参数在 {@code request} 下；{@code outOrderInfoList} 对齐菜鸟为集合，一次只提交 1 条，
     * {@code outOrderId} 必填且同 appid 唯一。{@code accessOption.accessCode} 由蜂巢平台填充，不用传。
     * {@code itemId}/{@code itemVersion} 取自「查询寄件服务详情」返回的 code/version；沙箱「当日取」为 3000000080。
     * 重量传 {@code outOrderInfoList[0].weight}（kg）；首重续重由平台回填。平台用 {@code fc_order_no} 调菜鸟。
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

        // 接口输出含 orderId / cnAccountId / mailNo / fc_order_no / outOrderId

    }

    /**
     * 查询蜂巢侧寄件订单详情
     * <p>
     * 可在 {@code local.properties} 配置 {@code GUOGUO_FC_ORDER_NO}（或 {@code GUOGUO_OUT_ORDER_NO}）。
     */
    @Test
    public void querySendOrderFullDetail() throws Exception {
        String appId = ExampleConfig.value("FC_APP_ID", "");
        String appSecret = ExampleConfig.value("FC_APP_SECRET", "");
        Assumptions.assumeFalse(appId.isEmpty() || appSecret.isEmpty(),
                "跳过：未配置 FC_APP_ID / FC_APP_SECRET");
        String fcOrderNo = "FC20261222165634989591";
        String outOrderNo = ExampleConfig.value("GUOGUO_OUT_ORDER_NO", "");
        Assumptions.assumeFalse(fcOrderNo.isEmpty() && outOrderNo.isEmpty(),
                "跳过：未配置 GUOGUO_FC_ORDER_NO 或 GUOGUO_OUT_ORDER_NO");

        ApiClient client = OpenApiClients.create(ExampleConfig.gateway());
        Map<String, String> biz = new LinkedHashMap<String, String>();
        if (!fcOrderNo.isEmpty()) {
            biz.put("fc_order_no", fcOrderNo);
        } else {
            biz.put("out_order_no", outOrderNo);
        }
        Map<String, String> form = SignedForm.build(appId, appSecret, biz);

        CainiaoGuoguoApi api = new CainiaoGuoguoApi(client);
        CainiaoGuoguoQuerySendOrderFullDetail200Response resp = api.cainiaoGuoguoQuerySendOrderFullDetail(
                form.get("appid"),
                form.get("sign"),
                form.get("timestamp"),
                fcOrderNo.isEmpty() ? null : fcOrderNo,
                fcOrderNo.isEmpty() ? outOrderNo : null);

        assertNotNull(resp);
        assertEquals(Integer.valueOf(0), resp.getCode(),
                "message=" + resp.getMessage() + " trace_id=" + resp.getTraceId() + hint(resp.getCode()));
        CainiaoGuoguoQuerySendOrderFullDetail200ResponseData data = resp.getData();
        assertNotNull(data);
        System.out.println("querySendOrderFullDetail ok: fcOrderNo=" + data.getFcOrderNo()
                + " status=" + data.getOrderStatus() + "/" + data.getOrderStatusDesc()
                + " payStatus=" + data.getPayStatus() + " chargeAmount=" + data.getChargeAmount());
        System.out.println(client.getJSON().serialize(resp));
    }

    /**
     * 分页查询蜂巢侧寄件订单列表（仅返回本 appid，按创建时间倒序）。
     */
    @Test
    public void querySendOrderList() throws Exception {
        String appId = ExampleConfig.value("FC_APP_ID", "");
        String appSecret = ExampleConfig.value("FC_APP_SECRET", "");
        Assumptions.assumeFalse(appId.isEmpty() || appSecret.isEmpty(),
                "跳过：未配置 FC_APP_ID / FC_APP_SECRET");

        int pageNo = 1;
        int pageSize = 20;
        ApiClient client = OpenApiClients.create(ExampleConfig.gateway());
        Map<String, String> biz = new LinkedHashMap<String, String>();
        biz.put("page_no", String.valueOf(pageNo));
        biz.put("page_size", String.valueOf(pageSize));
        Map<String, String> form = SignedForm.build(appId, appSecret, biz);

        CainiaoGuoguoApi api = new CainiaoGuoguoApi(client);
        CainiaoGuoguoQuerySendOrderList200Response resp = api.cainiaoGuoguoQuerySendOrderList(
                form.get("appid"),
                form.get("sign"),
                form.get("timestamp"),
                null,
                null,
                pageNo,
                pageSize,
                null,
                null);

        assertNotNull(resp);
        assertEquals(Integer.valueOf(0), resp.getCode(),
                "message=" + resp.getMessage() + " trace_id=" + resp.getTraceId() + hint(resp.getCode()));
        CainiaoGuoguoQuerySendOrderList200ResponseData data = resp.getData();
        assertNotNull(data);
        System.out.println("querySendOrderList ok: total=" + data.getTotal()
                + " size=" + (data.getList() == null ? 0 : data.getList().size()));
        System.out.println(client.getJSON().serialize(resp));
    }

    /**
     * 订单重新支付（先扣开发者余额，成功后触发菜鸟代扣；幂等防重复扣款）。
     * <p>
     * 需在 {@code local.properties} 配置 {@code GUOGUO_FC_ORDER_NO}（或 {@code GUOGUO_OUT_ORDER_NO}）。
     * 注意：成功会真实扣减开发者余额并触发上游代扣。
     */
    @Test
    public void repaySendOrder() throws Exception {
        String appId = ExampleConfig.value("FC_APP_ID", "");
        String appSecret = ExampleConfig.value("FC_APP_SECRET", "");
        Assumptions.assumeFalse(appId.isEmpty() || appSecret.isEmpty(),
                "跳过：未配置 FC_APP_ID / FC_APP_SECRET");
        String fcOrderNo = ExampleConfig.value("GUOGUO_FC_ORDER_NO", "");
        String outOrderNo = ExampleConfig.value("GUOGUO_OUT_ORDER_NO", "");
        Assumptions.assumeFalse(fcOrderNo.isEmpty() && outOrderNo.isEmpty(),
                "跳过：未配置 GUOGUO_FC_ORDER_NO 或 GUOGUO_OUT_ORDER_NO");

        ApiClient client = OpenApiClients.create(ExampleConfig.gateway());
        Map<String, String> biz = new LinkedHashMap<String, String>();
        if (!fcOrderNo.isEmpty()) {
            biz.put("fc_order_no", fcOrderNo);
        } else {
            biz.put("out_order_no", outOrderNo);
        }
        Map<String, String> form = SignedForm.build(appId, appSecret, biz);

        CainiaoGuoguoApi api = new CainiaoGuoguoApi(client);
        CainiaoGuoguoRepaySendOrder200Response resp = api.cainiaoGuoguoRepaySendOrder(
                form.get("appid"),
                form.get("sign"),
                form.get("timestamp"),
                fcOrderNo.isEmpty() ? null : fcOrderNo,
                fcOrderNo.isEmpty() ? outOrderNo : null);

        assertNotNull(resp);
        assertEquals(Integer.valueOf(0), resp.getCode(),
                "message=" + resp.getMessage() + " trace_id=" + resp.getTraceId() + hint(resp.getCode()));
        CainiaoGuoguoRepaySendOrder200ResponseData data = resp.getData();
        assertNotNull(data);
        System.out.println("repaySendOrder ok: fcOrderNo=" + data.getFcOrderNo()
                + " chargeAmount=" + data.getChargeAmount() + " alreadyPaid=" + data.getAlreadyPaid());
        System.out.println(client.getJSON().serialize(resp));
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

        // 推荐传蜂巢单号 fcOrderNo（或 outOrderId），服务端校验 appid 归属并自动回填菜鸟单号/账号
        String fcOrderNo = ExampleConfig.value("GUOGUO_FC_ORDER_NO", "");
        Assumptions.assumeFalse(fcOrderNo.isEmpty(), "跳过：未配置 GUOGUO_FC_ORDER_NO");

        Map<String, Object> request = new LinkedHashMap<String, Object>();
        request.put("fcOrderNo", fcOrderNo);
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
        System.out.println("cancelSendOrder ok: fcOrderNo=" + fcOrderNo);
        System.out.println("cancelSendOrder raw: " + client.getJSON().serialize(resp));
        // cancelSendOrder raw: {"code":0,"data":{},"message":"ok","trace_id":"551c2f94-e758-42a5-b023-03d4c6639dbf"}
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
        String fcOrderNo = ExampleConfig.value("GUOGUO_FC_ORDER_NO", "");
        Assumptions.assumeFalse(fcOrderNo.isEmpty(), "跳过：未配置 GUOGUO_FC_ORDER_NO");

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

        // request（推荐传 fcOrderNo 或 outOrderId，服务端校验 appid 归属并自动回填菜鸟单号/账号）
        Map<String, Object> request = new LinkedHashMap<String, Object>();
        request.put("fcOrderNo", fcOrderNo);
        request.put("operatorType", 1);
        request.put("externalUserId", "12345678");
        // 只能填备注编码 1-21，多个用英文逗号分隔；15 别敲门，16 别按门铃
        request.put("userRemark", "15,16");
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
        System.out.println("modifySendOrder ok: fcOrderNo=" + fcOrderNo);
        System.out.println("modifySendOrder raw: " + client.getJSON().serialize(resp));
    }
}
