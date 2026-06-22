export default {
  "admin": {
    "name": "管理员",
    "roleId": "1",
    "description": "拥有系统全部权限",
    "menus": [
      {
        "name": "用户管理",
        "children": [
          {
            "name": "用户信息",
            "path": "/sys/usermanage"
          }
        ]
      },
      {
        "name": "内容管理",
        "children": [
          {
            "name": "轮播图管理",
            "path": "/carousel/index"
          },
          {
            "name": "通知公告管理",
            "path": "/notice/index"
          },
          {
            "name": "留言反馈管理",
            "path": "/feedback/index"
          }
        ]
      },
      {
        "name": "物品分类管理",
        "children": [
          {
            "name": "分类信息",
            "path": "/itemcategory/index"
          }
        ]
      },
      {
        "name": "失物管理",
        "children": [
          {
            "name": "失物信息",
            "path": "/lostitem/index"
          },
          {
            "name": "失物审核",
            "path": "/lostitem/review"
          },
          {
            "name": "失物统计",
            "path": "/lostitem/statistics"
          }
        ]
      },
      {
        "name": "招领管理",
        "children": [
          {
            "name": "招领信息",
            "path": "/founditem/index"
          },
          {
            "name": "招领审核",
            "path": "/founditem/review"
          },
          {
            "name": "招领统计",
            "path": "/founditem/statistics"
          }
        ]
      },
      {
        "name": "认领管理",
        "children": [
          {
            "name": "认领信息",
            "path": "/claimapply/index"
          },
          {
            "name": "认领审核",
            "path": "/claimapply/review"
          }
        ]
      },
      {
        "name": "仲裁申请",
        "children": [
          {
            "name": "申请判定",
            "path": "/arbitration/judge"
          },
          {
            "name": "申请记录",
            "path": "/arbitration/index"
          }
        ]
      },
      {
        "name": "消息管理",
        "children": [
          {
            "name": "消息推送",
            "path": "/messagepushrecord/push"
          },
          {
            "name": "消息统计",
            "path": "/messagepushrecord/statistics"
          }
        ]
      },
      {
        "name": "校园资讯管理",
        "children": [
          {
            "name": "资讯发布",
            "path": "/news/create"
          },
          {
            "name": "资讯信息",
            "path": "/news/index"
          }
        ]
      },
      {
        "name": "校园交流管理",
        "children": [
          {
            "name": "帖子管理",
            "path": "/post/index"
          },
          {
            "name": "评论管理",
            "path": "/comment/index"
          }
        ]
      },
      {
        "name": "数据统计",
        "children": [
          {
            "name": "失物数据分析",
            "path": "/statistics/lost"
          },
          {
            "name": "招领数据分析",
            "path": "/statistics/found"
          },
          {
            "name": "认领成功率统计",
            "path": "/statistics/claim"
          }
        ]
      }
    ]
  }
}