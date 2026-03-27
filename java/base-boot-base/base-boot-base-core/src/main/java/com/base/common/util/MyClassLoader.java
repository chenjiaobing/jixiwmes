package com.base.common.util;

import java.net.URLDecoder;
import java.nio.charset.StandardCharsets;

/**
 * 自定义类加载工具类
 *
 * @author 张代浩
 */
public class MyClassLoader extends ClassLoader {

	/**
	 * 根据类全路径名获取 Class 对象
	 */
	public static Class<?> getClassByScn(String className) {
		try {
			return Class.forName(className);
		} catch (ClassNotFoundException e) {
			throw new RuntimeException(className + " not found!", e);
		}
	}

	/**
	 * 获取对象所属类的全路径（包名+类名）
	 */
	public static String getPackPath(Object object) {
		if (object == null) {
			throw new IllegalArgumentException("参数不能为空！");
		}
		return object.getClass().getName();
	}

	/**
	 * 获取类所在的项目路径
	 */
	public static String getAppPath(Class<?> cls) {
		if (cls == null) {
			throw new IllegalArgumentException("参数不能为空！");
		}

		ClassLoader loader = cls.getClassLoader();
		String clsName = cls.getName() + ".class";
		Package pack = cls.getPackage();
		StringBuilder path = new StringBuilder();

		if (pack != null) {
			String packName = pack.getName();
			if (packName.startsWith("java.") || packName.startsWith("javax.")) {
				throw new IllegalArgumentException("不要传送系统类！");
			}

			clsName = clsName.substring(packName.length() + 1);
			if (packName.indexOf(".") < 0) {
				path.append(packName).append("/");
			} else {
				int start = 0, end;
				while ((end = packName.indexOf(".", start)) != -1) {
					path.append(packName, start, end).append("/");
					start = end + 1;
				}
				path.append(packName.substring(start)).append("/");
			}
		}

		java.net.URL url = loader.getResource(path + clsName);
		if (url == null) {
			throw new RuntimeException("无法获取类路径：" + cls.getName());
		}

		String realPath = url.getPath();
		int pos = realPath.indexOf("file:");
		if (pos > -1) {
			realPath = realPath.substring(pos + 5);
		}

		pos = realPath.indexOf(path + clsName);
		if (pos > 0) {
			realPath = realPath.substring(0, pos - 1);
		}

		if (realPath.endsWith("!")) {
			realPath = realPath.substring(0, realPath.lastIndexOf("/"));
		}

		try {
			realPath = URLDecoder.decode(realPath, String.valueOf(StandardCharsets.UTF_8));
		} catch (Exception e) {
			throw new RuntimeException("路径解码失败", e);
		}

		return realPath;
	}
}