package com.company.adminapi.excel;

import java.time.LocalDateTime;

import com.alibaba.excel.annotation.ExcelProperty;

import com.company.adminapi.easyexcel.converter.UserInfoConverter;
import lombok.Data;

/**
 * 字典数据
 *
 * @author CodeGenerator
 * @date 2023-04-14
 */
@Data
public class SysDictDataExcel {

	/**
	 * id
	 */
	@ExcelProperty(value = "id")
	private Integer id;

	/**
	 * 字典类型
	 */
	@ExcelProperty(value = "字典类型")
	private String dictType;

	/**
	 * 字典编码
	 */
	@ExcelProperty(value = "字典编码")
	private String dictCode;

	/**
	 * 字典值
	 */
	@ExcelProperty(value = "字典值")
	private String dictValue;

	/**
	 * 字典排序
	 */
	@ExcelProperty(value = "字典排序")
	private Integer dictSort;

	/**
	 * 是否默认(Y:是,N:否)
	 */
	@ExcelProperty(value = "是否默认(Y:是,N:否)")
	private String isDefault;

	/**
	 * 状态(ON:正常,OFF:停用)
	 */
	@ExcelProperty(value = "状态(ON:正常,OFF:停用)")
	private String status;

	/**
	 * 字典备注
	 */
	@ExcelProperty(value = "字典备注")
	private String dictRemark;

	/**
	 * 备注
	 */
	@ExcelProperty(value = "备注")
	private String remark;

	/**
	 * 创建时间
	 */
	@ExcelProperty(value = "创建时间")
	private LocalDateTime createTime;

	/**
	 * 创建人
	 */
	@ExcelProperty(value = "创建人", converter = UserInfoConverter.class)
	private Integer createBy;

	/**
	 * 更新时间
	 */
	@ExcelProperty(value = "更新时间")
	private LocalDateTime updateTime;

	/**
	 * 更新人
	 */
	@ExcelProperty(value = "更新人", converter = UserInfoConverter.class)
	private Integer updateBy;

}
