package com.api.autohttpf.test.dubbotest;

import com.api.autoengine.core.TestAssert;
import com.api.autoengine.core.TestCore;
import com.api.autoengine.dto.RequestObject;
import com.api.autoengine.dto.TestResponeData;
import com.api.autohttpf.common.utils.SingletonLazy;
import com.api.autohttpf.common.utils.SingletonLazyDown;
import org.apache.jmeter.config.Arguments;
import org.apache.jmeter.protocol.java.sampler.AbstractJavaSamplerClient;
import org.apache.jmeter.protocol.java.sampler.JavaSamplerContext;
import org.apache.jmeter.samplers.SampleResult;

import java.text.SimpleDateFormat;
import java.util.*;
import java.util.concurrent.ConcurrentHashMap;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

public class DubboApiPerformance extends AbstractJavaSamplerClient {
    TestCore Core = null;
    static List<RequestObject> requestObjectList = new ArrayList<>();
    static ConcurrentHashMap<String, List<String>> hashMap = new ConcurrentHashMap<>();
    static ConcurrentHashMap<String, RequestObject> requestObjectConcurrentHashMap = new ConcurrentHashMap<>();


    public void setupTest(JavaSamplerContext context) {
        String MysqlUrl = context.getParameter("mysqlurl");
        String MysqlUserName = context.getParameter("mysqlusername");
        String MysqlPass = context.getParameter("mysqlpassword");
        Core = new TestCore(MysqlUrl, MysqlUserName, MysqlPass, getLogger());
        requestObjectList = SingletonLazy.getInstance(context, getLogger()).getRequestObjectList();
        requestObjectConcurrentHashMap = SingletonLazy.getInstance(context, getLogger()).getRequestObjectConcurrentHashMap();
        getLogger().info(" setupTest SingletonLazy.isInitialdataflag())-------------------------------------------------------------------------"+SingletonLazy.isInitialdataflag());

        while ((requestObjectList == null) && (SingletonLazy.isInitialdataflag())) {
            try {
                Thread.sleep(10);
            } catch (InterruptedException e) {
                getLogger().info(" setupTest sleep-------------------------------------------------------------------------" + e.getMessage());
            }
        }

        getLogger().info(" setupTest finish-------------------------------------------------------------------------");
        super.setupTest(context);
    }

    public Arguments getDefaultParameters() {
        Arguments params = new Arguments();
        //定义一个参数，显示到Jmeter的参数列表中，第一个参数为参数默认的显示名称，第二个参数为默认值
        params.addArgument("mysqlurl", "11");
        params.addArgument("mysqlusername", "15");
        params.addArgument("mysqlpassword", "11");
        params.addArgument("slaverId", "15");
        params.addArgument("planid", "cornerservice2020-10-21-tag-100");
        params.addArgument("batchname", "11");
        params.addArgument("sceneid", "11");
        params.addArgument("scenename", "11");
        params.addArgument("batchid", "11");
        params.addArgument("caseid", "11");
        params.addArgument("reportlogfolder", "/opt/");
        params.addArgument("casereportfolder", "/opt/");
        return params;
    }

    public SampleResult runTest(JavaSamplerContext ctx) {
        SampleResult results = new SampleResult();
        if (SingletonLazy.isInitialdataflag()) {
            getLogger().info(" runTest-------------------------------------------------------------------------");
            String caseid = ctx.getParameter("caseid");
            RequestObject requestObject = requestObjectConcurrentHashMap.get(caseid);
            results.sampleStart();
            TestAssert TestAssert = new TestAssert(getLogger());
            long Start = new Date().getTime();
            String AssertInfo = "";
            String ErrorInfo = "";
            String ActualResult = "";
            try {
                getLogger().info("start SendCaseRequest 。。。。。。。。。。。。。。。。。。。。。。。。。。。。。。。。。:");
                TestResponeData responeData = Core.request(requestObject);// SendCaseRequest(requestObject, Core);
                getLogger().info("Finish SendCaseRequest 。。。。。。。。。。。。。。。。。。。。。。。。。。。。。。。。。:");
                ActualResult = responeData.getResponeContent();
                AssertInfo = Core.FixAssert(TestAssert, requestObject.getApicasesAssertList(), responeData);
            } catch (Exception e) {
                getLogger().info(" 用例" + requestObject.getCasename() + "执行异常 。。。。。。。。。。。。。。。。。。。。。。。。。。。。。。。。。:" + e.getMessage());
            } finally {
                long End = new Date().getTime();
                results.setSuccessful(TestAssert.isCaseresult());
                results.sampleEnd();
                WriteToList(TestAssert, AssertInfo, End - Start, ErrorInfo, ActualResult, requestObject);
                getLogger().info(" 用例" + requestObject.getCasename() + " 收集结果完成 。。。。。。。。。。。。。。。。。。。。。。。。。。。。。。。。。:");
            }
        }
        return results;
    }


    private void WriteToList(TestAssert testAssert, String assertInfo, long time, String ErrorInfo, String ActualResult, RequestObject requestObject) {
        try {
            StringBuilder stringBuilder = new StringBuilder();
            String header = "";
            String Params = "";
            String PostData = "";
            Map<String, Object> paramsmap = new HashMap<>();
            Date d = new Date();
            SimpleDateFormat sdf = new SimpleDateFormat("yyyy-MM-dd HH:mm:ss");
            String dateNowStr = sdf.format(d);

            stringBuilder.append(requestObject.getCaseid() + "$$");
            stringBuilder.append(requestObject.getTestplanid() + "$$");
            stringBuilder.append(requestObject.getBatchname() + "$$");
            stringBuilder.append(requestObject.getSlaverid() + "$$");
            stringBuilder.append(testAssert.isCaseresult() + "$$");

            Pattern p = Pattern.compile("\r|\n");
            Matcher m = p.matcher(ActualResult);
            ActualResult = m.replaceAll("");
            stringBuilder.append(ActualResult.replace(System.getProperty("line.separator"), "") + "$$");

            Matcher massert = p.matcher(assertInfo);
            assertInfo = massert.replaceAll("");
            stringBuilder.append(assertInfo.replace(System.getProperty("line.separator"), "") + "$$");

            stringBuilder.append(time + "$$");
            stringBuilder.append(requestObject.getExpect() + "$$");

            Matcher merror = p.matcher(ErrorInfo);
            ErrorInfo = merror.replaceAll("");
            stringBuilder.append(ErrorInfo.replace(System.getProperty("line.separator"), "") + "$$");
            stringBuilder.append(dateNowStr + "$$");
            stringBuilder.append(dateNowStr + "$$");
            stringBuilder.append("admin" + "$$");

            Map<String, Object> headermap = requestObject.getHeader().getParams();
            for (String key : headermap.keySet()) {
                header = header + key + " ：" + headermap.get(key);
            }
            header = header.replace("'", "''");
            paramsmap = requestObject.getParamers().getParams();
            for (String key : paramsmap.keySet()) {
                Params = Params + key + " ：" + paramsmap.get(key) + " ";
            }
            if (!Params.isEmpty()) {
                PostData = "参数：" + Params;
            } else {
                PostData = requestObject.getPostData();
            }
            PostData = PostData.replace("'", "''");

            stringBuilder.append(header + "$$");

            Matcher postdatam = p.matcher(PostData);
            PostData = postdatam.replaceAll("");
            stringBuilder.append(PostData.replace(System.getProperty("line.separator"), "") + "$$");
            stringBuilder.append(requestObject.getResource() + "$$");
            stringBuilder.append(requestObject.getRequestmMthod() + "$$");
            stringBuilder.append(requestObject.getProjectid() + "$$");
            stringBuilder.append(requestObject.getSceneid());
            synchronized (hashMap) {
                if (!hashMap.containsKey(requestObject.getCaseid())) {
                    List<String> resut = new ArrayList<>();
                    resut.add(stringBuilder + System.getProperty("line.separator"));
                    hashMap.put(requestObject.getCaseid(), resut);
                } else {
                    hashMap.get(requestObject.getCaseid()).add(stringBuilder + System.getProperty("line.separator"));
                }
            }
            getLogger().error("保存性能报告数据到hashMap完成 ：" + stringBuilder);
        } catch (Exception ex) {
            getLogger().error("用例运行结束保存日志发生异常，请检查!" + ex.getMessage());
        }
    }


    public void teardownTest(JavaSamplerContext ctx) {
        getLogger().info(" teardownTest-------------------------------------------------------------------------");
        SingletonLazyDown.getInstance(hashMap, ctx, getLogger(), requestObjectConcurrentHashMap);
        super.teardownTest(ctx);
    }

}
