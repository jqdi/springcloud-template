package com.company.framework.messagedriven.constants;

/**
 * 广播事件常量
 * 为什么广播消息不配置到application-messagedriven.yml？
 * 因为广播不是针对某个服务，而是针对所有服务，使用常量管理起来更加清晰
 */
public interface BroadcastConstants {

	String PREFIX = "broadcast";

	// 部署事件
	interface DEPLOY {
		// 交换机
		String EXCHANGE = BroadcastConstants.PREFIX + "-deploy";
	}

	// 设备信息事件
	interface DEVICE_INFO {
		// 交换机
		String EXCHANGE = BroadcastConstants.PREFIX + "-device_info";

		String PREFIX = BroadcastConstants.PREFIX + "-device_info";
		// 队列
		String DEVICE_INFO_RECORD_QUEUE = PREFIX + "-device_info_record";
	}

	// 用户来源事件
	interface USER_SOURCE {
		// 交换机
		String EXCHANGE = BroadcastConstants.PREFIX + "-user_source";

		String PREFIX = BroadcastConstants.PREFIX + "-user_source";
		// 队列
		String SOURCE_RECORD_QUEUE = PREFIX + "-source_record";
	}

    // 用户创建事件（user_info新增1条数据）
    // 如果是按用户维度定义注册事件，可监听该事件
    interface USER_CREATE {
        // 交换机
        String EXCHANGE = BroadcastConstants.PREFIX + "-user_create";

        String PREFIX = BroadcastConstants.PREFIX + "-user_create";
        // 队列
        String TEST_QUEUE = PREFIX + "-test";
    }

    // 用户绑定客户端事件（user_client新增1条数据）
    // 如果是按客户端维度定义注册事件，可监听该事件
    interface USER_BIND_CLIENT {
        // 交换机
        String EXCHANGE = BroadcastConstants.PREFIX + "-user_bind_client";

        String PREFIX = BroadcastConstants.PREFIX + "-user_bind_client";
        // 队列
        String TEST_QUEUE = PREFIX + "-test";
    }

    // 用户绑定认证信息事件（user_client删除1条数据）
    interface BIND_OAUTH {
        // 交换机
        String EXCHANGE = BroadcastConstants.PREFIX + "-bind_oauth";

        String PREFIX = BroadcastConstants.PREFIX + "-bind_oauth";
        // 队列
        String BIND_EMAIL_QUEUE = PREFIX + "-bind_email";
        String BIND_MOBILE_QUEUE = PREFIX + "-bind_mobile";
    }

    // 用户解绑认证信息事件
    interface UNBIND_OAUTH {
        // 交换机
        String EXCHANGE = BroadcastConstants.PREFIX + "-unbind_oauth";

        String PREFIX = BroadcastConstants.PREFIX + "-unbind_oauth";
        // 队列
        String UNBIND_EMAIL_QUEUE = PREFIX + "-unbind_email";
        String UNBIND_MOBILE_QUEUE = PREFIX + "-unbind_mobile";
    }

	// 用户登录事件
	interface USER_LOGIN {
		// 交换机
		String EXCHANGE = BroadcastConstants.PREFIX + "-user_login";

		String PREFIX = BroadcastConstants.PREFIX + "-user_login";
		// 队列
		String LOGIN_RECORD_QUEUE = PREFIX + "-login_record";
		String USER_DEVICE_QUEUE = PREFIX + "-user_device";
		String INCR_EXPIRELOGINTIMES_QUEUE = PREFIX + "-incr_expirelogintimes";
	}

	// 用户登出事件
	interface USER_LOGOUT {
		// 交换机
		String EXCHANGE = BroadcastConstants.PREFIX + "-user_logout";

		String PREFIX = BroadcastConstants.PREFIX + "-user_logout";
		// 队列
		String USER_DEVICE_QUEUE = PREFIX + "-user_device";
	}

	// 优惠券发放事件
	interface SEND_COUPON {
		// 交换机
		String EXCHANGE = BroadcastConstants.PREFIX + "-send_coupon";

		String PREFIX = BroadcastConstants.PREFIX + "-send_coupon";
		// 队列
		String SUBSCRIBE_RECEIVE_QUEUE = PREFIX + "-subscribe_receive";
		String SUBSCRIBE_TOUSE_QUEUE = PREFIX + "-subscribe_touse";
		String SUBSCRIBE_EXPIRE_QUEUE = PREFIX + "-subscribe_expire";
	}

    // 订单创建事件
    interface ORDER_CREATE {
        // 交换机
        String EXCHANGE = BroadcastConstants.PREFIX + "-order_create";

        String PREFIX = BroadcastConstants.PREFIX + "-order_create";
        // 队列
        String SMS_QUEUE = PREFIX + "-sms";
        String COUNTMONEY_QUEUE = PREFIX + "-countmoney";
    }

	// 退款申请结果事件
	interface REFUND_APPLY_RESULT {
		// 交换机
		String EXCHANGE = BroadcastConstants.PREFIX + "-refund_apply_result";

		String PREFIX = BroadcastConstants.PREFIX + "-refund_apply_result";
		// 队列
		String MEMBER_BUY_QUEUE = PREFIX + "-member_buy";
		String GOODS_REFUND_QUEUE = PREFIX + "-goods_refund";
		String RECHARGE_REFUND_QUEUE = PREFIX + "-recharge";
	}

	// 购买会员-支付成功事件
	interface MEMBER_BUY_PAY_SUCCESS {
		// 交换机
		String EXCHANGE = BroadcastConstants.PREFIX + "-member_buy_pay_success";

		String PREFIX = BroadcastConstants.PREFIX + "-member_buy_pay_success";
		// 队列
//		String GOODS_REFUND_QUEUE = PREFIX + "-goods_refund";
	}

	// 配送订单-支付成功事件
	interface DISTRIBUTE_PAY_SUCCESS {
		// 交换机
		String EXCHANGE = BroadcastConstants.PREFIX + "-distribute_pay_success";

		String PREFIX = BroadcastConstants.PREFIX + "-distribute_pay_success";
		// 队列
//		String GOODS_REFUND_QUEUE = PREFIX + "-goods_refund";
	}

	// 子订单demo3-支付成功事件
	interface SUBORDERDEMO3_PAY_SUCCESS {
		// 交换机
		String EXCHANGE = BroadcastConstants.PREFIX + "-subOrderDemo3_pay_success";

		String PREFIX = BroadcastConstants.PREFIX + "-subOrderDemo3_pay_success";
		// 队列
//		String GOODS_REFUND_QUEUE = PREFIX + "-goods_refund";
	}

	// 充值-支付成功事件
	interface RECHARGE_PAY_SUCCESS {
		// 交换机
		String EXCHANGE = BroadcastConstants.PREFIX + "-recharge_pay_success";

		String PREFIX = BroadcastConstants.PREFIX + "-recharge_pay_success";
		// 队列
//		String GOODS_REFUND_QUEUE = PREFIX + "-goods_refund";
	}

}
