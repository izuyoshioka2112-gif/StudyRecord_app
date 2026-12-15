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
import com.example.demo.service.DataCleanupService;
import com.example.demo.service.MenuService;
import com.example.demo.service.StudyRecordService;

import lombok.RequiredArgsConstructor;

@Controller
@RequiredArgsConstructor
public class MenuController {

	private final StudyRecordService recordService;
	private final MenuService menuService;
	private final DataCleanupService dataCleanupService;

	@GetMapping(UrlConst.MENU)
	public String view(Model model, Authentication authentication) {
		Integer loginId = menuService.getLoginId(authentication);
		menuService.setMenuData(model, loginId);
		model.addAttribute("editMode", false);
		model.addAttribute("reviewMode", false);

		dataCleanupService.oldDataRecord();

		model.addAttribute("tomorrow", LocalDate.now().plusDays(1));

		return UrlConst.MENU;
	}

	@PostMapping("/record/add")
	public String addRecord(@RequestParam LocalDate studyDate, @RequestParam List<Integer> labelId,
			@RequestParam String memo, Authentication authentication) {
		Integer loginId = menuService.getLoginId(authentication);
		recordService.addRecord(loginId, studyDate, labelId, memo);

		dataCleanupService.oldDataRecord();

		return "redirect:/menu";
	}

	@PostMapping("/record/delete")
	public String deleteRecord(@RequestParam Integer recordId) {
		recordService.deleteRcord(recordId);
		return "redirect:/menu";
	}

	//	編集用
	@GetMapping("/record/edit")
	public String editRecord(@RequestParam Integer recordId, Model model, Authentication authentication) {
		Integer loginId = menuService.getLoginId(authentication);
		menuService.setMenuData(model, loginId);

		Study_recordEntity study = recordService.getRecord(recordId);
		model.addAttribute("study", study);

		List<Integer> selectLabeList = recordService.getLabelIds(recordId);
		model.addAttribute("selectLabeList", selectLabeList);
		model.addAttribute("reviewMode", false);
		model.addAttribute("editMode", true);

		return UrlConst.MENU;
	}

	@PostMapping("/record/update")
	public String updateRecord(@RequestParam Integer recordId, @RequestParam LocalDate studyDate,
			@RequestParam List<Integer> labelId, @RequestParam String memo, Authentication authentication) {

		Integer loginId = menuService.getLoginId(authentication);
		recordService.upgateRecord(recordId, loginId, studyDate, labelId, memo);
		return "redirect:/menu";
	}

}
