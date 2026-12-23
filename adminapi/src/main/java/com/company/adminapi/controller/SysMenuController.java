package com.company.adminapi.controller;

import java.util.ArrayList;
import java.util.List;

import javax.servlet.http.HttpServletResponse;
import javax.validation.constraints.Min;
import javax.validation.constraints.NotNull;

import cn.hutool.core.lang.tree.TreeUtil;
import com.company.adminapi.resp.RouterResp;
import com.company.system.api.enums.SysMenuEnum;
import com.company.system.api.response.SysMenuResp;
import org.apache.commons.lang3.StringUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.util.CollectionUtils;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.company.adminapi.annotation.OperationLog;
import com.company.adminapi.annotation.RequirePermissions;
import com.company.adminapi.easyexcel.ExcelUtil;
import com.company.adminapi.enums.OperationLogEnum.BusinessType;
import com.company.adminapi.excel.SysMenuExcel;

import com.company.token.accesscontrol.annotation.RequireLogin;
import com.company.framework.context.HeaderContextUtil;
import com.company.framework.util.PropertyUtils;
import com.company.adminapi.feign.client.SysMenuFeign;
import com.company.system.api.request.SysMenuReq;
import com.company.common.response.PageResp;

@Validated
@RestController
@RequestMapping("/sysMenu")
public class SysMenuController {

	@Autowired
	private SysMenuFeign sysMenuFeign;

	@RequirePermissions("system:sysMenu:query")
	@GetMapping("/page")
	public PageResp<SysMenuResp> page(@NotNull @Min(value = 1) Long current, @NotNull Long size, Integer parentId,
											  String menuName, String menuType, String status, Integer visible, String perms,
											  String createTimeStart, String createTimeEnd) {
		return sysMenuFeign.page(current, size, parentId, menuName, menuType, status, visible, perms, createTimeStart, createTimeEnd);
	}

	@RequirePermissions("system:sysMenu:query")
	@GetMapping("/tree")
	public List<SysMenuResp> tree(Integer parentId, String menuName, Integer orderNum, String menuType,
										  String status, Integer visible, String perms,
										  String createTimeStart, String createTimeEnd) {
		List<SysMenuResp> sysMenuResps = sysMenuFeign.list(parentId, menuName, orderNum, menuType, status, visible, perms,
				createTimeStart, createTimeEnd);
        List<SysMenuResp> rootList = TreeUtil.build(sysMenuResps, 0, SysMenuResp::getId, SysMenuResp::getParentId, SysMenuResp::setChildrenList);
//		Map<Integer, SysMenuResp> menuMap = sysMenuResps.stream().collect(Collectors.toMap(SysMenuResp::getId, Function.identity()));
//		Set<Integer> childrenId = new HashSet<>();
//		sysMenuResps.forEach(menu -> {
//			if (menu.getParentId() == null || menu.getParentId() == 0) {
//				return;
//			}
//			SysMenuResp parent = menuMap.get(menu.getParentId());
//			if (parent != null) {
//				if (parent.getChildrenList() == null) {
//					parent.setChildrenList(new ArrayList<>());
//				}
//				parent.getChildrenList().add(menu);
//				childrenId.add(menu.getId());
//			}
//		});
//		List<SysMenuResp> rootList = sysMenuResps.stream().filter(m -> !childrenId.contains(m.getId())).collect(Collectors.toList());
		return rootList;
	}

	@RequirePermissions("system:sysMenu:query")
	@GetMapping("/query")
	public SysMenuResp query(@NotNull Integer id) {
		return sysMenuFeign.query(id);
	}

	@OperationLog(title = "菜单权限保存", businessType = BusinessType.INSERT)
	@RequirePermissions("system:sysMenu:save")
	@PostMapping("/save")
	public Boolean save(@RequestBody SysMenuReq sysMenuReq) {
		return sysMenuFeign.save(sysMenuReq);
	}

	@OperationLog(title = "菜单权限更新", businessType = BusinessType.UPDATE)
	@RequirePermissions("system:sysMenu:update")
	@PostMapping("/update")
	public Boolean update(@RequestBody SysMenuReq sysMenuReq) {
		return sysMenuFeign.update(sysMenuReq);
	}

	@OperationLog(title = "菜单权限删除", businessType = BusinessType.DELETE)
	@RequirePermissions("system:sysMenu:remove")
	@PostMapping("/remove")
	public Boolean remove(@RequestBody List<Integer> idList) {
        if (CollectionUtils.isEmpty(idList)) {
            return true;
        }
        return sysMenuFeign.remove(idList);
	}

	@OperationLog(title = "菜单权限导出", businessType = BusinessType.EXPORT, isSaveResponseData = false)
	@RequirePermissions("system:sysMenu:export")
	@GetMapping("/export")
	public void export(HttpServletResponse response, Integer parentId, String menuName, Integer orderNum, String menuType,
					   String status, Integer visible, String perms, String createTimeStart, String createTimeEnd) {
		List<SysMenuResp> listResp = sysMenuFeign.list(parentId, menuName, orderNum, menuType, status, visible, perms,
				createTimeStart, createTimeEnd);
		List<SysMenuExcel> excelList = PropertyUtils.copyArrayProperties(listResp, SysMenuExcel.class);
		ExcelUtil.write2httpResponse(response, "菜单权限", SysMenuExcel.class, excelList);
	}

	@RequireLogin
	@GetMapping(value = "/getRouters")
	public List<RouterResp> getRouters() {
		Integer userId = HeaderContextUtil.currentUserIdInt();
        List<SysMenuResp> sysMenuResps = sysMenuFeign.listByUserId(userId);
        List<SysMenuResp> rootList = TreeUtil.build(sysMenuResps, 0, SysMenuResp::getId, SysMenuResp::getParentId, SysMenuResp::setChildrenList);
        return buildRouters(rootList);
	}

	private List<RouterResp> buildRouters(List<SysMenuResp> nodeList) {
		List<RouterResp> routers = new ArrayList<>();

		for (SysMenuResp node : nodeList) {
			RouterResp router = new RouterResp();
			router.setHidden(SysMenuEnum.Visible.HIDE.getCode().equals(node.getVisible()));
			router.setName(StringUtils.capitalize(node.getPath()));
			// 获取路由地址
			String routerPath = node.getPath();
			if (node.getParentId() == 0 && SysMenuEnum.Type.DIR.getCode().equals(node.getMenuType())) {
				routerPath = "/" + routerPath;
			}
			router.setPath(routerPath);
			router.setRedirect(StringUtils.isNotBlank(node.getRedirect()) ? node.getRedirect() : null);
			// 获取组件信息
			String component = SysMenuEnum.Component.LAYOUT.getCode();
			if (StringUtils.isNotBlank(node.getComponent())) {
				component = node.getComponent();
			}
			router.setComponent(component);
			RouterResp.Meta meta = new RouterResp.Meta();
			meta.setTitle(node.getMenuName());
			meta.setIcon(node.getIcon());
			router.setMeta(meta);
			List<SysMenuResp> cMenus = node.getChildrenList();
			if (!CollectionUtils.isEmpty(cMenus) && SysMenuEnum.Type.DIR.getCode().equals(node.getMenuType())) {
				router.setChildren(buildRouters(cMenus));
			}
			routers.add(router);
		}

		return routers;
	}
}
