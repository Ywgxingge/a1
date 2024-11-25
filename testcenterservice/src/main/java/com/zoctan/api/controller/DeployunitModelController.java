package com.zoctan.api.controller;

import com.zoctan.api.core.response.Result;
import com.zoctan.api.core.response.ResultGenerator;
import com.zoctan.api.entity.Api;
import com.zoctan.api.entity.Deployunit;
import com.zoctan.api.entity.DeployunitModel;
import com.zoctan.api.entity.Dubboapi;
import com.zoctan.api.service.*;
import com.github.pagehelper.PageHelper;
import com.github.pagehelper.PageInfo;
import org.springframework.web.bind.annotation.*;
import tk.mybatis.mapper.entity.Condition;

import javax.annotation.Resource;
import java.util.List;
import java.util.Map;

/**
 * @author SeasonFan
 * @date 2022/11/24
 */
@RestController
@RequestMapping("/deployunit/model")
public class DeployunitModelController {
    @Resource
    private DeployunitModelService deployunitModelService;

    @Resource
    private DeployunitService deployunitService;

    @Resource
    private ApiService apiService;

    @Resource
    private DubboapiService dubboapiService;

    @Resource
    private ApicasesService apicasesService;


    @PostMapping
    public Result add(@RequestBody DeployunitModel deployunitModel) {

        Condition con = new Condition(DeployunitModel.class);
        con.createCriteria().andCondition("deployunitid = " + deployunitModel.getDeployunitid())
                .andCondition("modelname = '" + deployunitModel.getModelname().replace("'", "''") + "'");
        if (deployunitModelService.ifexist(con) > 0) {
            return ResultGenerator.genFailedResult("此微服务模块已经存在");
        } else {
            deployunitModelService.save(deployunitModel);
            return ResultGenerator.genOkResult();
        }
    }

    @DeleteMapping("/{id}")
    public Result delete(@PathVariable Long id) {
        DeployunitModel deployunitModel = deployunitModelService.getById(id);
        if (deployunitModel != null) {
            long deployunitid = deployunitModel.getDeployunitid();
            Deployunit deployunit = deployunitService.getById(deployunitid);
            String servicetype = deployunit.getServicetype();
            if (servicetype.equals("Http服务")) {
                Condition con = new Condition(Api.class);
                con.createCriteria().andCondition("modelid = " + id);
                List<Api> apiList = apiService.listByCondition(con);
                if (apiList.size() > 0) {
                    return ResultGenerator.genFailedResult("存在正在使用此的api，无法删除");
                }
            }
            if (servicetype.equals("Dubbo服务")) {
                Condition con = new Condition(Dubboapi.class);
                con.createCriteria().andCondition("modelid = " + id);
                List<Dubboapi> apiList = dubboapiService.listByCondition(con);
                if (apiList.size() > 0) {
                    return ResultGenerator.genFailedResult("存在正在使用此的api，无法删除");
                }
            }
            deployunitModelService.deleteById(id);
        } else {
            return ResultGenerator.genFailedResult("未找到此微服务模块");
        }
        return ResultGenerator.genOkResult();
    }

    @PatchMapping
    public Result update(@RequestBody DeployunitModel deployunitModel) {
        deployunitModelService.update(deployunitModel);
        return ResultGenerator.genOkResult();
    }

    @GetMapping("/{id}")
    public Result detail(@PathVariable Long id) {
        DeployunitModel deployunitModel = deployunitModelService.getById(id);
        return ResultGenerator.genOkResult(deployunitModel);
    }

    @GetMapping
    public Result list(@RequestParam(defaultValue = "0") Integer page,
                       @RequestParam(defaultValue = "0") Integer size) {
        PageHelper.startPage(page, size);
        List<DeployunitModel> list = deployunitModelService.listAll();
        PageInfo<DeployunitModel> pageInfo = PageInfo.of(list);
        return ResultGenerator.genOkResult(pageInfo);
    }

    /**
     * 更新自己的资料
     */
    @PutMapping("/detail")
    public Result updateDeploy(@RequestBody final DeployunitModel deployunitModel) {
        Condition con = new Condition(DeployunitModel.class);
        con.createCriteria().andCondition("deployunitid = " + deployunitModel.getDeployunitid())
                .andCondition("modelname = '" + deployunitModel.getModelname().replace("'", "''") + "'")
                .andCondition("id <> " + deployunitModel.getId());
        if (deployunitModelService.ifexist(con) > 0) {
            return ResultGenerator.genFailedResult("此微服务模块已经存在");
        } else {
            DeployunitModel existdeployunitModel = deployunitModelService.getById(deployunitModel.getId());
            long deployunitid = existdeployunitModel.getDeployunitid();
            Deployunit deployunit = deployunitService.getById(deployunitid);
            String servicetype = deployunit.getServicetype();
            if (servicetype.equals("Http服务")) {
                apiService.updateApibymodelid(deployunitModel.getId(),deployunitModel.getModelname());
            }
            if (servicetype.equals("Dubbo服务")) {
                dubboapiService.updateApibymodelid(deployunitModel.getId(),deployunitModel.getModelname());
            }
            apicasesService.updateApibymodelid(deployunitModel.getId(),deployunitModel.getModelname());
            this.deployunitModelService.updateDeploy(deployunitModel);
            return ResultGenerator.genOkResult();
        }
    }

    /**
     * 输入框查询
     */
    @PostMapping("/search")
    public Result search(@RequestBody final Map<String, Object> param) {
        Integer page = Integer.parseInt(param.get("page").toString());
        Integer size = Integer.parseInt(param.get("size").toString());
        PageHelper.startPage(page, size);
        final List<DeployunitModel> list = this.deployunitModelService.findDeployModelWithName(param);
        PageInfo<DeployunitModel> pageInfo = PageInfo.of(list);
        return ResultGenerator.genOkResult(pageInfo);
    }
}
