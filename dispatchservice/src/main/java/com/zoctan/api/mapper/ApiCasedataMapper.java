package com.zoctan.api.mapper;

import com.zoctan.api.core.mapper.MyMapper;
import com.zoctan.api.entity.ApiCasedata;
import org.apache.ibatis.annotations.Param;

import java.util.List;
import java.util.Map;

public interface ApiCasedataMapper extends MyMapper<ApiCasedata> {

    void saveCasedata(List<ApiCasedata> casedataMap);


    List<ApiCasedata> getparamvaluebycaseidandtype(final Map<String, Object> params);

    List<ApiCasedata> getbycaseid(@Param("caseid") Long caseid);

    List<ApiCasedata> getdataidbyapiidandtypeandparatype(@Param("apiid") Long apiid, @Param("propertytype") String PrppertyType, @Param("paramstype") String paramstype);

    List<ApiCasedata> getdataidbyapiidandtypeandapiparam(Long apiid, @Param("propertytype") String PrppertyType, @Param("apiparam") String apiparam);

    List<ApiCasedata> getdataidbyapiidandtype(Long apiid, @Param("propertytype") String PrppertyType);

    void deleteparamvaluebycaseidandtype(@Param("caseid") Long caseid, @Param("propertytype") String propertytype);

    void deletcasedatabyid(@Param("caseid") Long caseid);

    void updateparambycaseidandprotypeandapiparam(@Param("caseid") Long caseid, @Param("propertytype") String propertytype, @Param("apiparam") String param3, @Param("apiparam") String param4, @Param("paramstype") String param5,@Param("encyptype") String param6);

}