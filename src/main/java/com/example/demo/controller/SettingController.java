package com.example.demo.controller;

import java.util.List;

import org.springframework.context.MessageSource;
import org.springframework.security.core.Authentication;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestParam;

import com.example.demo.constant.MsgConstant;
import com.example.demo.constant.UrlConst;
import com.example.demo.entity.StudyLabelEntity;
import com.example.demo.service.MenuService;
import com.example.demo.service.StudyLabelService;
import com.example.demo.util.AppUtil;

import lombok.RequiredArgsConstructor;

@Controller
@RequiredArgsConstructor
public class SettingController {
	private final StudyLabelService service;
	private final MessageSource messageSource;
	private final MenuService menuService;

	@GetMapping(UrlConst.SETTING)
	public String view(Model model, Authentication authentication) {
		// Authenticationがセキュリティからログインしてるユーザ情報を取得

		Integer loginId = menuService.getLoginId(authentication);
		List<StudyLabelEntity> labelList = service.getLabels(loginId);
		model.addAttribute("labelList", labelList);
		String message = AppUtil.getMessage(messageSource, MsgConstant.DATA_LABEL_ERROR);
		model.addAttribute("errorMsg", message);
		return "setting";
	}

	@PostMapping("/label/add")
//	@RequestParamがhtmlと対応してる
	public String addLabe(@RequestParam String labelName, Authentication authentication) {
		Integer loginId = menuService.getLoginId(authentication);

		service.addLabel(loginId, labelName);

		return "redirect:/setting";
	}

	@PostMapping("/label/delete")
	public String deleteLabel(@RequestParam Integer id) {
		service.daleteLabel(id);
		return "redirect:/setting";
	}
}
