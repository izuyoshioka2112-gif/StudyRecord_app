package com.example.demo.controller;

import org.springframework.context.MessageSource;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;

import com.example.demo.constant.MsgConstant;
import com.example.demo.constant.UrlConst;
import com.example.demo.form.SignupForm;
import com.example.demo.service.SignupService;
import com.example.demo.util.AppUtil;

import lombok.RequiredArgsConstructor;

@Controller
@RequestMapping(UrlConst.SIGNUP)
@RequiredArgsConstructor
public class SignupController {

	private final SignupService service;

	private final MessageSource messageSource;

	@GetMapping
	public String view(Model model, SignupForm form) {
		return "signup";
	}

	@PostMapping
	// modelattributeは入力値を直接返す、渡す特性がある
	public String signup(Model model, @Validated SignupForm form, BindingResult bdResult) {
		System.out.print("受け取ったよ");
		var getname = form.getLoginId();
		var getpwd = form.getPassword();
		if (getname == null || getname.isBlank()) {
			var errorMessage = AppUtil.getMessage(messageSource, MsgConstant.USER_WRONG_INPUT);
			model.addAttribute("message", errorMessage);
			model.addAttribute("hideFieldErrors", true);
			return "signup";
		}

		if (getpwd == null || getpwd.isBlank()) {
			var errorMessage = AppUtil.getMessage(messageSource, MsgConstant.PASS_WRONG_INPUT);
			model.addAttribute("message", errorMessage);
			model.addAttribute("hideFieldErrors", true);
			return "signup";
		}
		if (bdResult.hasErrors()) {
			return "signup";
			// ここはモデルに詰め込まなくても、タイムリーフの方で勝手に返してくれるらしい
		}
		var userInfoOpt = service.resistUserInfo(form);
		if (userInfoOpt.isEmpty()) {
			var message = AppUtil.getMessage(messageSource, MsgConstant.SIGNUP_LOGINID);
			model.addAttribute("message", message);
			return "signup";
		}

		return "redirect:/login";
	}
}
