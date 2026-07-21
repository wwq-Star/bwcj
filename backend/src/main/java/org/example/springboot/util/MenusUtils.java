package org.example.springboot.util;


import org.example.springboot.entity.Menu;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.util.ArrayList;
import java.util.List;
import java.util.stream.Collectors;

public class MenusUtils {
    private static final Logger LOGGER = LoggerFactory.getLogger(MenusUtils.class);
    public static List<Menu> allocMenus(List<Menu> allMenuList, String role) {
        List<Menu> childMenus = new ArrayList<>();
        List<Menu> parentMenus = new ArrayList<>();
        LOGGER.info("allMenu"+allMenuList.toString());
        for (Menu menu : allMenuList) {
            // 过滤掉不显示的菜单
            if (menu.getIsVisible() == null || !menu.getIsVisible()) {
                continue;
            }
            
            String roles = menu.getRole();

            if(role==null){
                if (menu.getPid() == null) {
                    parentMenus.add(menu);
                } else {
                    childMenus.add(menu);
                }
                continue;
            }
            if (roles != null && !roles.isEmpty()) {
                String[] roleArray = roles.split(",");
                for (String roleItem : roleArray) {
                    if (roleItem.equals(role)) {
                        if (menu.getPid() == null) {
                            parentMenus.add(menu);
                        } else {
                            childMenus.add(menu);
                        }
                        break; // 匹配到角色后，不需要继续检查其他角色
                    }
                }
            }
        }

        for (Menu parentMenu : parentMenus) {
            List<Menu> childrenList = childMenus.stream()
                    .filter(menu -> parentMenu.getId().equals(menu.getPid()))
                    .sorted((m1, m2) -> {
                        // 如果sortNum为null，则排在最后
                        if (m1.getSortNum() == null && m2.getSortNum() == null) return 0;
                        if (m1.getSortNum() == null) return 1;
                        if (m2.getSortNum() == null) return -1;
                        return m1.getSortNum().compareTo(m2.getSortNum());
                    })
                    .collect(Collectors.toList());
            parentMenu.setChildren(childrenList);
        }
        
        // 过滤掉没有子菜单且没有路径的父菜单（如果父菜单有路径，即使没有子菜单也保留）
        parentMenus = parentMenus.stream()
                .filter(menu -> {
                    // 如果有路径，保留
                    if (menu.getPath() != null && !menu.getPath().isEmpty()) {
                        return true;
                    }
                    // 如果没有路径但有子菜单，保留
                    if (menu.getChildren() != null && !menu.getChildren().isEmpty()) {
                        return true;
                    }
                    // 其他情况过滤掉
                    return false;
                })
                .collect(Collectors.toList());
        
        // 对父菜单也进行排序
        parentMenus.sort((m1, m2) -> {
            // 如果sortNum为null，则排在最后
            if (m1.getSortNum() == null && m2.getSortNum() == null) return 0;
            if (m1.getSortNum() == null) return 1;
            if (m2.getSortNum() == null) return -1;
            return m1.getSortNum().compareTo(m2.getSortNum());
        });
        
        LOGGER.info(parentMenus.toString());
        return parentMenus;
    }
}
