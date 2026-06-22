
export default [
    {
        "name": "首页",
        "isNav": true,
        "path": "/index/index",
        "component": () => import('@/views/index/index/index.vue')
    },
    {
        "name": "失物发布",
        "isNav": true,
        "path": "/lostitem/publish",
        "component": () => import('@/views/lostitem/publish/publish.vue')
    },
    {
        "name": "招领发布",
        "isNav": true,
        "path": "/founditem/publish",
        "component": () => import('@/views/founditem/publish/publish.vue')
    },
    {
        "name": "失物列表",
        "isNav": true,
        "path": "/lostitem/list",
        "component": () => import('@/views/lostitem/list/list.vue')
    },
    {
        "name": "失物详情",
        "path": "/lostitem/detail",
        "component": () => import('@/views/lostitem/detail/detail.vue')
    },
    {
        "name": "招领列表",
        "isNav": true,
        "path": "/founditem/list",
        "component": () => import('@/views/founditem/list/list.vue')
    },
    {
        "name": "招领详情",
        "path": "/founditem/detail",
        "component": () => import('@/views/founditem/detail/detail.vue')
    },
    {
        "name": "我的认领",
        "isNav": true,
        "isUserMenu": true,
        "path": "/user/myclaim",
        "component": () => import('@/views/user/myclaim/myclaim.vue')
    },
    {
        "name": "仲裁申请",
        "isNav": true,
        "isUserMenu": true,
        "path": "/user/arbitration",
        "component": () => import('@/views/user/arbitration/arbitration.vue')
    },
    {
        "name": "校园资讯",
        "isNav": true,
        "path": "/news/list",
        "component": () => import('@/views/news/list/list.vue')
    },
    {
        "name": "资讯详情",
        "path": "/news/detail",
        "component": () => import('@/views/news/detail/detail.vue')
    },
    {
        "name": "通知公告详情",
        "path": "/notice/detail",
        "component": () => import('@/views/notice/detail/detail.vue')
    },
    {
        "name": "消息中心",
        "isNav": true,
        "isUserMenu": true,
        "path": "/message/center",
        "component": () => import('@/views/message/center/center.vue')
    },
    {
        "name": "留言反馈",
        "isNav": true,
        "isUserMenu": true,
        "path": "/user/feedback",
        "component": () => import('@/views/user/feedback/feedback.vue')
    },
    {
        "name": "校园交流",
        "isNav": true,
        "path": "/post/list",
        "component": () => import('@/views/post/list/list.vue')
    },
    {
        "name": "帖子详情",
        "path": "/post/detail",
        "component": () => import('@/views/post/detail/detail.vue')
    },
    {
        "name": "私信消息",
        "isUserMenu": true,
        "path": "/message/chat",
        "component": () => import('@/views/message/chat/chat.vue')
    },
    {
        "name": "我的失物",
        "isUserMenu": true,
        "path": "/user/mylost",
        "component": () => import('@/views/user/mylost/mylost.vue')
    },
    {
        "name": "我的招领",
        "isUserMenu": true,
        "path": "/user/myfound",
        "component": () => import('@/views/user/myfound/myfound.vue')
    },
    {
        "name": "认领申请详情",
        "path": "/claimapply/detail",
        "component": () => import('@/views/claimapply/detail/detail.vue')
    },
    {
        "name": "在线聊天",
        "path": "/syschat/detail",
        "component": () => import('@/views/syschat/detail/detail.vue')
    }
    ,
    {
        "name": "私信消息",
        "path": "/syschat/tenant",
        "component": () => import('@/views/syschat/tenant.vue')
    }
]