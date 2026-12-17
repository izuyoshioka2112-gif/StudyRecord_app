package com.example.demo.controller;

import java.time.LocalDate;
import java.util.List;

import org.springframework.security.core.Authentication;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestParam;

import com.example.demo.constant.UrlConst;
import com.example.demo.entity.Study_recordEntity;
import com.example.demo.service.MenuService;
import com.example.demo.service.ReviewService;
import com.example.demo.service.StudyRecordService;

import lombok.RequiredArgsConstructor;

@Controller
@RequiredArgsConstructor
public class ReviewController {
	private final StudyRecordService recordService; // 以前選択したラベルを引っ張ってくるため
	private final MenuService menuService;
	private final ReviewService reviewService;

	//	振り返り
	@GetMapping("/record/get/review")
	public String getReview(@RequestParam Integer recordId, Model model, Authentication authentication) {

		Integer loginId = menuService.getLoginId(authentication);
		// htmlに必要なデータ
		menuService.setMenuData(model, loginId);
		// 選択したデータの取得
		Study_recordEntity study = recordService.getRecord(recordId);
		model.addAttribute("study", study);
		model.addAttribute("editMode", false);
		model.addAttribute("reviewMode", true);

		menuService.setDate(model);
		return UrlConst.MENU;
	}

	@PostMapping("/record/post/review")
	public String addReview(@RequestParam Integer recordId, @RequestParam LocalDate studyDate,
			@RequestParam(required = false) List<Integer> labelId, @RequestParam String reviewMemo, Model model,
			Authentication authentication) {
		Integer loginId = menuService.getLoginId(authentication);
		System.out.println("受け取ったメモ：" + reviewMemo);
		reviewService.addReview(loginId, studyDate, labelId, reviewMemo);
		model.addAttribute("editMode", false);
		model.addAttribute("reviewMode", false);
		recordService.deleteRcord(recordId);
		menuService.setDate(model);
		return "redirect:/menu";
	}
}
