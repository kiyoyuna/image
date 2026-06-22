package com.work.project.util;
import com.work.project.dto.AuthorityDto;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
public class TreeConverter {

    public static List<TreeNode> convertToTree(List<AuthorityDto> data) {
        Map<Long, TreeNode> map = new HashMap<>();
        List<TreeNode> tree = new ArrayList<>();

        // 在构造节点时输出
        for (AuthorityDto node : data) {
            TreeNode treeNode = new TreeNode(Math.toIntExact(node.getId()), node.getName(), node.getUrl(),node.getPath(), new ArrayList<>());
            map.put(node.getId(), treeNode);
        }

// 构建树结构时输出
        for (AuthorityDto node : data) {
            TreeNode currentNode = map.get(node.getId());
            if (node.getParentId() != 0) {
                TreeNode parentNode = map.get(node.getParentId());
                if (parentNode != null) {
                    parentNode.getChildren().add(currentNode);
                }
            } else {
                tree.add(currentNode);
            }
        }

        return tree;
    }


    public static class TreeNode {
        private Integer id;
        private String name;
        private String perName;
        private String perUrl;
        private String url;
        private String path;

        private List<TreeNode> children;

        public TreeNode(Integer id, String name, String url, String path, List<TreeNode> children) {
            this.id = id;
            this.name = name;
            this.perName = name;
            this.path = path;
            this.url = url;
            this.perUrl = url;

            this.children = children;
        }

        // Getter and setter methods

        public Integer getId() {
            return id;
        }

        public String getName() {
            return name;
        }

        public String getPerName() {
            return perName;
        }

        public String getPerUrl() {
            return perUrl;
        }

        public String getPath() {
            return path;
        }
        


        public String getUrl() {
            return url;
        }

        public List<TreeNode> getChildren() {
            return children;
        }
    }


}