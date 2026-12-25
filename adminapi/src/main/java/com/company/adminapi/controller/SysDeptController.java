package com.company.adminapi.controller;

import java.util.List;
import java.util.Set;

import javax.servlet.http.HttpServletResponse;
import javax.validation.constraints.Min;
import javax.validation.constraints.NotNull;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.util.CollectionUtils;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;

import com.company.adminapi.annotation.OperationLog;
import com.company.adminapi.annotation.RequirePermissions;
import com.company.adminapi.easyexcel.ExcelUtil;
import com.company.adminapi.enums.OperationLogEnum.BusinessType;
import com.company.adminapi.excel.SysDeptExcel;
import com.company.adminapi.feign.client.SysDeptFeign;
import com.company.common.response.PageResp;
import com.company.framework.util.PropertyUtils;
import com.company.system.api.request.SysDeptReq;
import com.company.system.api.request.SysUserAssignDeptReq;
import com.company.system.api.response.SysDeptResp;

import cn.hutool.core.lang.tree.TreeUtil;

@Validated
@RestController
@RequestMapping("/sysDept")
public class SysDeptController {

	@Autowired
	private SysDeptFeign sysDeptFeign;

	@RequirePermissions("system:sysDept:query")
	@GetMapping("/page")
	public PageResp<SysDeptResp> page(@NotNull @Min(value = 1) Long current, @NotNull Long size, Integer parentId, String parentIds, String name, Integer orderNum, Integer status) {
		return sysDeptFeign.page(current, size, parentId, parentIds, name, orderNum, status);
	}

	@RequirePermissions("system:sysDept:query")
	@GetMapping("/query")
	public SysDeptResp query(@NotNull Integer id) {
		return sysDeptFeign.query(id);
	}

    @OperationLog(title = "部门保存", businessType = BusinessType.INSERT)
	@RequirePermissions("system:sysDept:save")
	@PostMapping("/save")
	public Boolean save(@RequestBody SysDeptReq sysDeptReq) {
		return sysDeptFeign.save(sysDeptReq);
	}

    @OperationLog(title = "部门更新", businessType = BusinessType.UPDATE)
	@RequirePermissions("system:sysDept:update")
	@PostMapping("/update")
	public Boolean update(@RequestBody SysDeptReq sysDeptReq) {
		return sysDeptFeign.update(sysDeptReq);
	}

    @OperationLog(title = "部门删除", businessType = BusinessType.DELETE)
	@RequirePermissions("system:sysDept:remove")
	@PostMapping("/remove")
	public Boolean remove(@RequestBody List<Integer> idList) {
        if (CollectionUtils.isEmpty(idList)) {
            return true;
        }
        return sysDeptFeign.remove(idList);
	}

	@OperationLog(title = "部门导出", businessType = BusinessType.EXPORT, isSaveResponseData = false)
	@RequirePermissions("system:sysDept:export")
	@GetMapping("/export")
	public void export(HttpServletResponse response, Integer parentId, String parentIds, String name, Integer orderNum, Integer status) {
		List<SysDeptResp> listResp = sysDeptFeign.list(parentId, parentIds, name, orderNum, status);
		List<SysDeptExcel> excelList = PropertyUtils.copyArrayProperties(listResp, SysDeptExcel.class);
		ExcelUtil.write2httpResponse(response, "部门", SysDeptExcel.class, excelList);
	}

    @RequirePermissions("system:sysMenu:query")
    @GetMapping("/tree")
    public List<SysDeptResp> tree(Integer parentId, String parentIds, String name, Integer orderNum, Integer status) {
        List<SysDeptResp> listResp = sysDeptFeign.list(parentId, parentIds, name, orderNum, status);
        return TreeUtil.build(listResp, 0, SysDeptResp::getId, SysDeptResp::getParentId, SysDeptResp::setChildren);
    }

	@RequirePermissions("system:sysDept:query")
	@GetMapping("/listDeptIdByUserId")
	public Set<Integer> listDeptIdByUserId(Integer userId) {
		return sysDeptFeign.listDeptIdByUserId(userId);
	}

	@RequirePermissions("system:sysDept:query")
	@GetMapping("/listUserIdByDeptId")
	public Set<Integer> listUserIdByDeptId(Integer deptId) {
		return sysDeptFeign.listUserIdByDeptId(deptId);
	}

	@OperationLog(title = "用户分配部门", businessType = BusinessType.GRANT)
	@RequirePermissions("system:sysDept:assignDept")
	@PostMapping("/assignDept")
	public Boolean assignDept(@RequestBody SysUserAssignDeptReq req) {
		return sysDeptFeign.assignDept(req);
	}

}
