package com.example.demo.controller;

import java.util.List;
import java.util.Map;

import org.springframework.context.MessageSource;
import org.springframework.security.core.Authentication;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;

import com.example.demo.constant.MsgConstant;
import com.example.demo.constant.UrlConst;
import com.example.demo.entity.StudyLabelEntity;
import com.example.demo.service.HistoryService;
import com.example.demo.service.MenuService;
import com.example.demo.service.StudyLabelService;
import com.example.demo.util.AppUtil;

import lombok.RequiredArgsConstructor;

@Controller
@RequiredArgsConstructor
public class HistoryController {

	private final HistoryService historyService;
	private final MenuService menuService;
	private final MessageSource messageSource;
	private final StudyLabelService service;

	@GetMapping(UrlConst.HISTORY)
	public String view(Model model, Authentication authentication) {
		Integer loginId = menuService.getLoginId(authentication);
		historyService.setMenuData(model, loginId);

		List<StudyLabelEntity> labelListAll = service.getLabels(loginId);
		model.addAttribute("labelListAll", labelListAll);
		String message = AppUtil.getMessage(messageSource, MsgConstant.DATA_LABEL_ERROR);
		model.addAttribute("errorMsg", message);

		Map<String, Integer> labelCount = historyService.getLabelCount(loginId);
		model.addAttribute("labelCount", labelCount);

		return UrlConst.HISTORY;
	}
}
