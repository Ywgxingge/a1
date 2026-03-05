package com.api.autohttpf.common.utils;

import com.api.autoengine.dto.RequestObject;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

public class PerformanceDataCom {
    public Map<Long, List<RequestObject>> getRequestObjectList() {
        return requestObjectList;
    }

    public void setRequestObjectList(Map<Long, List<RequestObject>> requestObjectList) {
        this.requestObjectList = requestObjectList;
    }

    Map<Long, List<RequestObject>> requestObjectList;

    public ArrayList<HashMap<String, String>> getPlanScene() {
        return PlanScene;
    }

    public void setPlanScene(ArrayList<HashMap<String, String>> planScene) {
        PlanScene = planScene;
    }

    ArrayList<HashMap<String, String>> PlanScene;

}
