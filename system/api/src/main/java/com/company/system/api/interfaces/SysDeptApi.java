package com.company.system.api.interfaces;


import com.company.system.api.request.SysDeptReq;
import com.company.common.response.PageResp;
import com.company.system.api.request.SysUserAssignDeptReq;
import com.company.system.api.response.SysDeptResp;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestParam;

import java.util.Collection;
import java.util.List;
import java.util.Map;
import java.util.Set;

public interface SysDeptApi {

	@GetMapping("/page")
	PageResp<SysDeptResp> page(@RequestParam(value = "current") Long current, @RequestParam(value = "size") Long size, @RequestParam(value = "parentId", required = false) Integer parentId, @RequestParam(value = "parentIds", required = false) String parentIds, @RequestParam(value = "name", required = false) String name, @RequestParam(value = "orderNum", required = false) Integer orderNum, @RequestParam(value = "status", required = false) Integer status);

	@GetMapping("/list")
	List<SysDeptResp> list(@RequestParam(value = "parentId", required = false) Integer parentId, @RequestParam(value = "parentIds", required = false) String parentIds, @RequestParam(value = "name", required = false) String name, @RequestParam(value = "orderNum", required = false) Integer orderNum, @RequestParam(value = "status", required = false) Integer status);

	@GetMapping("/query")
	SysDeptResp query(@RequestParam("id") Integer id);

	@PostMapping("/save")
	Boolean save(@RequestBody SysDeptReq sysDeptReq);

	@PostMapping("/update")
	Boolean update(@RequestBody SysDeptReq sysDeptReq);

	@PostMapping("/remove")
	Boolean remove(@RequestBody List<Integer> idList);

    @GetMapping("/listDeptIdByUserId")
    Set<Integer> listDeptIdByUserId(@RequestParam("userId") Integer userId);

    @GetMapping("/listUserIdByDeptId")
    Set<Integer> listUserIdByDeptId(@RequestParam("deptId") Integer deptId);

    @PostMapping("/assignDept")
    Boolean assignDept(@RequestBody SysUserAssignDeptReq req);

    @PostMapping("/mapDeptIdsByUserIds")
    Map<Integer, Set<Integer>> mapDeptIdsByUserIds(@RequestBody Collection<Integer> userIds);

    @PostMapping("/mapNameById")
    Map<Integer, String> mapNameById(@RequestBody Collection<Integer> ids);
}
