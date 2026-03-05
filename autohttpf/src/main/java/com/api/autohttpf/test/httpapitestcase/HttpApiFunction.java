package com.api.autohttpf.test.httpapitestcase;

import com.api.autoengine.core.TestCore;
import com.api.autoengine.dto.ApicasesReportstatics;
import com.api.autoengine.dto.RequestObject;
//import com.api.autohttpf.core.Check;
import com.api.autoengine.core.TestMysqlHelp;
import org.apache.jmeter.config.Arguments;
import org.apache.jmeter.protocol.java.sampler.AbstractJavaSamplerClient;
import org.apache.jmeter.protocol.java.sampler.JavaSamplerContext;
import org.apache.jmeter.samplers.SampleResult;

import java.math.BigDecimal;
import java.util.*;

public class HttpApiFunction extends AbstractJavaSamplerClient {
    TestCore Core = null;
    HashMap<Long, Long> DepnumsMap = null;
    boolean initialdataflag = true;
    Map<Long, List<RequestObject>> requestObjectList = null;
    TestMysqlHelp testMysqlHelp = null;

    public void setupTest(JavaSamplerContext ctx) {
        String MysqlUrl = ctx.getParameter("mysqlurl");
        String MysqlUserName = ctx.getParameter("mysqlusername");
        String MysqlPass = ctx.getParameter("mysqlpassword");
        String SlaverId = ctx.getParameter("SlaverId");
        String planid = ctx.getParameter("planid");
        String BatchName = ctx.getParameter("batchname");
        String DispatchIds = ctx.getParameter("DispatchIds");
        String[] SceneArray = DispatchIds.split(",");
        testMysqlHelp = new TestMysqlHelp(MysqlUrl , MysqlUserName, MysqlPass, getLogger());
        getLogger().info("druid... planid:" + planid + " batchname:" + BatchName + " SlaverId:" + SlaverId + " SceneIds:" + DispatchIds);
        try {
            Core = new TestCore(testMysqlHelp, getLogger());
        } catch (NoClassDefFoundError ex) {
            initialdataflag = false;
            for (String SceneID : SceneArray) {
                testMysqlHelp.UpdateBatchScene(planid, BatchName, SceneID, "待处理");
            }
            testMysqlHelp.UpdateSlaverStatus(SlaverId, "空闲");
            getLogger().info("NoClassDefFoundError:" + ex.getMessage());
        }
//        initialdataflag = Core.checkt(planid, BatchName, SceneArray);
        if (initialdataflag) {
            requestObjectList = Core.InitalTestData(planid, BatchName, SlaverId, DispatchIds);
            DepnumsMap = Core.GetDepNums();
        }
        super.setupTest(ctx);
    }

    public Arguments getDefaultParameters() {
        Arguments params = new Arguments();
        params.addArgument("planid", "14");
        params.addArgument("batchname", "1");
        params.addArgument("DispatchIds", "14");
        params.addArgument("SlaverId", "1");
        params.addArgument("mysqlurl", "/opt/");
        params.addArgument("mysqlusername", "/opt/");
        params.addArgument("mysqlpassword", "/opt/");
        return params;
    }

    // 测试执行的循环体，根据线程数和循环次数的不同可执行多次，类似于LoadRunner中的Action方法
    public SampleResult runTest(JavaSamplerContext ctx) {
        SampleResult results = new SampleResult();
        if (initialdataflag) {
            String SlaverId = ctx.getParameter("SlaverId");
            String planid = ctx.getParameter("planid");
            String BatchName = ctx.getParameter("batchname");
            results.sampleStart();
            HashMap<Long, ApicasesReportstatics> dep = new HashMap<Long, ApicasesReportstatics>();
            boolean scenestopflag = false;
            boolean scenecasestopflag = false;
            ArrayList<HashMap<String, String>> PlanScene = Core.GetSceneByPlan(planid);
            for (HashMap<String, String> psmap : PlanScene) {
                String Sceneid = psmap.get("testscenenid");
                String SceneName = "";
                try {
                    ArrayList<HashMap<String, String>> result = Core.GetSceneByid(Sceneid);
                    if (result.size() > 0) {
                        SceneName = result.get(0).get("scenename");
                        RequestObject re = new RequestObject();
                        re.setTestplanid(planid);
                        re.setBatchname(BatchName);
                        re.setSlaverid(SlaverId);
                        re.setSceneid(Long.parseLong(Sceneid));
                        re.setScenename(SceneName);
                        re.setCaseid("0");
                        getLogger().info(SceneName + " 开始处理场景前置条件-========================================================================：");
                        Core.FixSceneCondition(re);
                        getLogger().info(SceneName + " 完成处理场景前置条件-========================================================================：");

                        ArrayList<HashMap<String, String>> batchresult = Core.GetBatchByPBS(planid, BatchName, Sceneid);
                        String status = "";
                        if (result.size() > 0) {
                            status = batchresult.get(0).get("status");
                        }
                        getLogger().info("执行计划 ------------------------------------------------------------------------------。:" + BatchName + " SceneName：" + SceneName + "状态：" + status);
                        if (status.equalsIgnoreCase("停止中") || scenestopflag) {
                            scenestopflag = true;
                            getLogger().info("执行计划 ---------被人工停止  。。。。。。。。。。。。。---------------------------------------------------------------------。:" + BatchName + " SceneName：" + SceneName + "状态：" + status);
                            Core.updatebatchdispatchcasestatus(planid, SlaverId, Sceneid, BatchName, "已停止");
                        } else {
                            for (RequestObject requestObject : requestObjectList.get(Long.parseLong(Sceneid))) {
                                Long Depid = Long.parseLong(requestObject.getDeployunitid());
                                if (!dep.containsKey(Depid)) {
                                    ApicasesReportstatics statics = new ApicasesReportstatics();
                                    statics.setBatchname(BatchName);
                                    statics.setTestplanid(planid);
                                    statics.setSlaverid(SlaverId);
                                    statics.setDeployunitname(requestObject.getDeployunitname());
                                    statics.setTestplanname(requestObject.getTestplanname());
                                    statics.setProjectid(requestObject.getProjectid());
                                    statics.setDeployunitid(requestObject.getDeployunitid());
                                    statics.setTotalpasscases("0");
                                    statics.setTotalfailcases("0");
                                    statics.setRuntime("0");
                                    statics.setTotalcases(DepnumsMap.get(Depid).toString());
                                    dep.put(Long.parseLong(requestObject.getDeployunitid()), statics);
                                    getLogger().info(" 收集统计信息 ------------------------------------------------------------------------------。:" + requestObject.getCasename());
                                }
                                if (scenecasestopflag) {
                                    Core.updatedispatchcasestatus(planid, requestObject.getCaseid(), SlaverId, Sceneid, BatchName, "已停止");
                                    getLogger().info(" 用例已停止 ------------------------------------------------------------------------------。:" + requestObject.getCasename() + " 停止标记：" + requestObject.getStopflag());
                                } else {
                                    for (int i = 0; i < requestObject.getLoop(); i++) {
                                        try {
                                            long startTime = System.currentTimeMillis();
                                            boolean assertflag = Core.FixCase(requestObject, ctx, results);
                                            getLogger().info(" 用例" + requestObject.getCasename() + " 断言结果：" + assertflag);
                                            long endTime = System.currentTimeMillis();
                                            long duration = endTime - startTime;
                                            ApicasesReportstatics apicasesReportstatics1 = dep.get(Long.parseLong(requestObject.getDeployunitid()));
                                            if (!assertflag)
                                            {
                                                Long FailCaseNums = Long.parseLong(apicasesReportstatics1.getTotalpasscases());
                                                FailCaseNums = FailCaseNums + 1;
                                                apicasesReportstatics1.setTotalfailcases(FailCaseNums.toString());
                                                String CaseStopFlag = requestObject.getStopflag();
                                                getLogger().info(" 用例" + requestObject.getCasename() + " 暂停标志：" + CaseStopFlag);
                                                if (CaseStopFlag.equalsIgnoreCase("当前场景")) {
                                                    scenecasestopflag = true;
                                                }
                                                if (CaseStopFlag.equalsIgnoreCase("当前集合")) {
                                                    scenecasestopflag = true;
                                                    scenestopflag = true;
                                                }
                                                if (CaseStopFlag.equalsIgnoreCase("无")) {
                                                    scenecasestopflag = false;
                                                    scenestopflag = false;
                                                }
                                            } else {
                                                Long PassCaseNums = Long.parseLong(apicasesReportstatics1.getTotalpasscases());
                                                PassCaseNums = PassCaseNums + 1;
                                                apicasesReportstatics1.setTotalpasscases(PassCaseNums.toString());
                                            }
                                            Long Time = Long.parseLong(apicasesReportstatics1.getRuntime());
                                            Time = Time + duration;
                                            apicasesReportstatics1.setRuntime(Time.toString());
                                            dep.put(Long.parseLong(requestObject.getDeployunitid()), apicasesReportstatics1);
                                        } catch (Exception e) {
                                            getLogger().info(" 用例" + requestObject.getCasename() + "执行异常 。。。。。。。。。。。。。。。。。。。。。。。。。。。。。。。。。:" + e.getMessage());
                                        }
                                    }
                                }
                            }
                        }
                    }
                } catch (Exception e) {
                    getLogger().info(" 场景:" + SceneName + "执行失败异常 。。。。。。。。。。。。。。。。。。。。。。。。。。。。。。。。。:" + e.getMessage());
                }
                if (scenestopflag) {
                    Core.FinisBatchScene(planid, BatchName, Sceneid.toString(), "已停止");
                } else {
                    Core.FinisBatchScene(planid, BatchName, Sceneid.toString(), "已完成");
                }
            }
            if (PlanScene.size() > 0) {
                for (Long DepID : dep.keySet()) {
                    Core.SaveReportStatics(dep.get(DepID));
                }
                Core.FinisPlanBatchAllCase(planid, BatchName, SlaverId);
            } else {
                getLogger().info(" planid:" + planid + " 集合下无场景。。。。。。。。。。。。。。。。。。。。。。。。");
            }
            results.sampleEnd();
        }
        return results;
    }

    public void teardownTest(JavaSamplerContext ctx) {
        String SlaverId = ctx.getParameter("SlaverId");
        try {
            Core.UpdateSlaverStatus(SlaverId, "空闲");
        } catch (Exception exception) {
            getLogger().info("UpdateSlaverStatus 。。。。。。。。。。。。。。。。。。。。。。。。。。。。。。。。。:" + exception.getMessage());
        }
        super.teardownTest(ctx);
    }

    public static void main(String[] args) {
        Arguments params = new Arguments();
        params.addArgument("planid", "3");
        params.addArgument("batchname", "t3");
        params.addArgument("DispatchIds", "4,");
        params.addArgument("SlaverId", "5");
        params.addArgument("mysqlurl", "jdbc:mysql://127.0.0.1:3306/testcenter?useUnicode=true&useSSL=false&allowMultiQueries=true&characterEncoding=utf-8&useLegacyDatetimeCode=false&serverTimezone=UTC");
        params.addArgument("mysqlusername", "test");
        params.addArgument("mysqlpassword", "test");

        JavaSamplerContext ctx = new JavaSamplerContext(params);
        HttpApiFunction test = new HttpApiFunction();
        test.setupTest(ctx);
        test.runTest(ctx);
        test.teardownTest(ctx);
        System.exit(0);

    }

    public String AutoMeterPreScriptFun() throws Exception
    {
        try
        {
            String name= "1111";
            return name;
        } catch (Exception exception)
        {
            throw new Exception(exception.getMessage());
        }
    }
}
