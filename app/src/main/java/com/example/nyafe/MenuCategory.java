package com.example.nyafe;

import java.util.List;

public class MenuCategory {
    private String name;
    private List<MenuItem> menuItems;

    public MenuCategory(String name, List<MenuItem> menuItems) {
        this.name = name;
        this.menuItems = menuItems;
    }

    public String getName() { return name; }
    public List<MenuItem> getMenuItems() { return menuItems; }

    public void setName(String name) { this.name = name; }
    public void setMenuItems(List<MenuItem> menuItems) { this.menuItems = menuItems; }
}
