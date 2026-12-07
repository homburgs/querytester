/*
 * The MIT License (MIT)
 *
 * Copyright © 2022 Sven Homburg, <homburgs@gmail.com>
 *
 * Permission is hereby granted, free of charge, to any person obtaining a copy
 * of this software and associated documentation files (the “Software”), to deal
 * in the Software without restriction, including without limitation the rights
 * to use, copy, modify, merge, publish, distribute, sublicense, and/or sell
 * copies of the Software, and to permit persons to whom the Software is
 * furnished to do so, subject to the following conditions:
 *
 * The above copyright notice and this permission notice shall be included in
 * all copies or substantial portions of the Software.
 *
 * THE SOFTWARE IS PROVIDED “AS IS”, WITHOUT WARRANTY OF ANY KIND, EXPRESS OR
 * IMPLIED, INCLUDING BUT NOT LIMITED TO THE WARRANTIES OF MERCHANTABILITY,
 * FITNESS FOR A PARTICULAR PURPOSE AND NONINFRINGEMENT. IN NO EVENT SHALL THE
 * AUTHORS OR COPYRIGHT HOLDERS BE LIABLE FOR ANY CLAIM, DAMAGES OR OTHER
 * LIABILITY, WHETHER IN AN ACTION OF CONTRACT, TORT OR OTHERWISE, ARISING FROM,
 * OUT OF OR IN CONNECTION WITH THE SOFTWARE OR THE USE OR OTHER DEALINGS IN
 * THE SOFTWARE.
 */

package com.hsofttec.querytester.icons;

import com.formdev.flatlaf.extras.FlatSVGIcon;

import javax.swing.*;

public class PluginIcons {
    public static final Icon PLUGIN_ICON = icon("appIcon");
    public static final Icon RUN = icon("run");
    public static final Icon ADD = icon("add");
    public static final Icon SETTINGS = icon("settings");
    public static final Icon REFRESH = icon("refresh");
    public static final Icon CLOSE = icon("close");
    public static final Icon FIRST = icon("first");
    public static final Icon BACK = icon("back");
    public static final Icon FORWARD = icon("forward");
    public static final Icon LAST = icon("last");
    public static final Icon LOCKED = icon("locked");
    public static final Icon FOLDER = icon("folder");
    public static final Icon NODE_STATIC = icon("node-static");
    public static final Icon NODE_PARAMETER = icon("node-parameter");
    public static final Icon NODE_CONSTANT = icon("node-constant");
    public static final Icon NODE_VARIABLE = icon("node-variable");
    public static final Icon NODE_FUNCTION = icon("node-function");
    public static final Icon DARK_MODE = icon("darkMode");
    public static final Icon LIGHT_MODE = icon("lightMode");

    private PluginIcons() {
    }

    private static Icon icon(String name) {
        return new FlatSVGIcon("icons/" + name + ".svg", 16, 16);
    }
}
