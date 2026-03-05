package com.api.autoengine.service;

import com.api.autoengine.dto.RequestObject;

public interface SubCondition {
    void DoSubCondition(long ConditionID, RequestObject requestObject);
}
