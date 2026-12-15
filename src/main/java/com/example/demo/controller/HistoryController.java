package com.example.demo.controller;

import java.util.List;
import java.util.Map;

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
import com.example.demo.service.DataCleanupService;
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
	private final DataCleanupService dataCleanupService;

	@GetMapping(UrlConst.HISTORY)
	public String view(Model model, Authentication authentication) {
		Integer loginId = menuService.getLoginId(authentication);
		historyService.setMenuData(model, loginId);

		List<StudyLabelEntity> labelListAll = service.getLabels(loginId);
		model.addAttribute("labelListAll", labelListAll);
		String message = AppUtil.getMessage(messageSource, MsgConstant.DATA_LABEL_ERROR);
		model.addAttribute("errorMsg", message);

		Map<Integer, Map<String, Integer>> labelCount = historyService.getLabelCount(loginId);
		model.addAttribute("labelCount", labelCount);

		model.addAttribute("searchMode", false);

		dataCleanupService.oldDataReview();

		return UrlConst.HISTORY;
	}

	@PostMapping("/label/search")
	public String labelSearch(@RequestParam Integer labelId, Model model, Authentication authentication) {
		Integer loginId = menuService.getLoginId(authentication);
		historyService.setMenuData(model, loginId);
		historyService.labelSearch(model, labelId);
		List<StudyLabelEntity> labelListAll = service.getLabels(loginId);
		model.addAttribute("labelListAll", labelListAll);
		String message = AppUtil.getMessage(messageSource, MsgConstant.DATA_LABEL_ERROR);
		model.addAttribute("errorMsg", message);

		Map<Integer, Map<String, Integer>> labelCount = historyService.getLabelCount(loginId);
		model.addAttribute("labelCount", labelCount);

		model.addAttribute("selectedLabelId", labelId);
		model.addAttribute("searchMode", true);
		return UrlConst.HISTORY;
	}

	@PostMapping("/memo/search")
	public String memoSearch(@RequestParam String keyword, Model model, Authentication authentication) {
		Integer loginId = menuService.getLoginId(authentication);
		historyService.setMenuData(model, loginId);
		historyService.memoSearch(model, loginId, keyword);

		List<StudyLabelEntity> labelListAll = service.getLabels(loginId);
		model.addAttribute("labelListAll", labelListAll);
		String message = AppUtil.getMessage(messageSource, MsgConstant.DATA_LABEL_ERROR);
		model.addAttribute("errorMsg", message);
		Map<Integer, Map<String, Integer>> labelCount = historyService.getLabelCount(loginId);
		model.addAttribute("labelCount", labelCount);
		model.addAttribute("searchMode", true);
		model.addAttribute("keyword", keyword);

		return UrlConst.HISTORY;
	}
}
