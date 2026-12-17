package com.example.demo.constant;

public class UrlConst {
	public static final String LOGIN = "/login";
	public static final String SIGNUP = "/signup";
	public static final String MENU = "/menu";
	public static final String SETTING = "/setting";
	public static final String HISTORY = "/history";
	public static final String REVIEW = "/review";
	public static final String[] NO_AUTHENTICATION_STRING = { LOGIN, SIGNUP, "/webjars/**", "/login.css" };
	// "/wedjars/**"はBootstrapやcssが確実に反映されるように
}
