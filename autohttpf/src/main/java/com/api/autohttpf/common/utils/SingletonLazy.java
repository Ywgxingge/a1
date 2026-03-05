package com.api.autohttpf.common.utils;

import com.api.autoengine.core.TestCore;
import com.api.autoengine.core.TestMysqlHelp;
import com.api.autoengine.dto.ApicasesReportstatics;
import com.api.autoengine.dto.RequestObject;
//import com.api.autohttpf.core.Check;
import org.apache.jmeter.protocol.java.sampler.JavaSamplerContext;
import org.apache.log.Logger;

import java.util.*;
import java.util.concurrent.ConcurrentHashMap;

public class SingletonLazy {

    public static Date time=new Date();
    private static volatile SingletonLazy instance = null;

    private SingletonLazy() {
    }

    public static SingletonLazy getInstance(JavaSamplerContext context, Logger getLogger) {
        if (instance == null) {
            synchronized (SingletonLazy.class) {
                if (instance == null) {
                    instance = new SingletonLazy();

                    getLogger.info(" start init pf data..........................................................");
                    String MysqlUrl = context.getParameter("mysqlurl");
                    String MysqlUserName = context.getParameter("mysqlusername");
                    String MysqlPass = context.getParameter("mysqlpassword");
                    String SlaverId = context.getParameter("slaverId");
                    String planid = context.getParameter("planid");
                    String BatchName = context.getParameter("batchname");
                    String SceneId = context.getParameter("sceneid");
                    String scenename = context.getParameter("scenename");
                    HashMap<Long, ApicasesReportstatics> dep = new HashMap<Long, ApicasesReportstatics>();
                    TestMysqlHelp testMysqlHelp = new TestMysqlHelp(MysqlUrl , MysqlUserName, MysqlPass, getLogger);
                    TestCore Core = new TestCore(testMysqlHelp, getLogger);
                    initialdataflag = Core.checkt(planid, BatchName, SceneId.split(","));
                    if (initialdataflag) {
                        getLogger.info(" start pre condition..........................................................");
                        RequestObject resece = new RequestObject();
                        resece.setTestplanid(planid);
                        resece.setBatchname(BatchName);
                        resece.setSlaverid(SlaverId);
                        resece.setSceneid(Long.parseLong(SceneId));
                        resece.setScenename(scenename);
                        resece.setCaseid("0");
                        try {
                            Core.FixSceneCondition(resece);
                        } catch (Exception exception) {
                            getLogger.info("pre condition Exception.........................................................." + exception.getMessage());
                        }
                        getLogger.info(" finish pre condition..........................................................");
                        getLogger.info(" planid:" + planid + " batchname:" + BatchName + " SlaverId:" + SlaverId + " SceneId:" + SceneId);
                        List<RequestObject> requestObjectList = Core.InitalPfTestData(planid, BatchName, SlaverId, SceneId);
                        getLogger.info(" start init pf data  requestObjectList.........................................................." + requestObjectList.size());

                        for (RequestObject re : requestObjectList) {
                            requestObjectCHashMap.put(re.getCaseid(), re);
                        }
                        getLogger.info(" start init pf data  requestObjectCHashMap.........................................................." + requestObjectCHashMap.size());
                        srequestObjectList = requestObjectList;
                        time = new Date();
                        ArrayList<HashMap<String, String>> result = Core.GetBatchByPBS(planid, BatchName, SceneId);
                        String Batchid = Core.getcaseValue("id", result);
                        Core.UpdateDispatchSceneStatus(planid, Batchid, SlaverId, SceneId, "执行中");
                        getLogger.info(" end init pf data..........................................................");
                    }
                }
            }
        }
        return instance;
    }


    public static boolean isInitialdataflag() {
        return initialdataflag;
    }

    private static boolean initialdataflag=true;

    public List<RequestObject> getRequestObjectList() {
        return srequestObjectList;
    }

    private static List<RequestObject> srequestObjectList;

    public static ConcurrentHashMap<String, RequestObject> getRequestObjectConcurrentHashMap() {
        return requestObjectCHashMap;
    }

    private static ConcurrentHashMap<String, RequestObject> requestObjectCHashMap = new ConcurrentHashMap<>();

}

