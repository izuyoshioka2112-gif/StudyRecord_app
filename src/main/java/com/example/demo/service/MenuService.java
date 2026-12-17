package com.example.demo.service;

import java.time.LocalDate;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

import org.springframework.context.MessageSource;
import org.springframework.security.core.Authentication;
import org.springframework.stereotype.Service;
import org.springframework.ui.Model;

import com.example.demo.constant.MsgConstant;
import com.example.demo.entity.StudyLabelEntity;
import com.example.demo.entity.Study_recordEntity;
import com.example.demo.entity.UserInfoEntity;
import com.example.demo.repository.UserInfoRepository;
import com.example.demo.util.AppUtil;

import lombok.RequiredArgsConstructor;

@Service
@RequiredArgsConstructor
public class MenuService {

	private final UserInfoRepository userInfoRepository;
	private final StudyLabelService labelService;
	private final StudyRecordService recordService;
	private final MessageSource messageSource;

	public Integer getLoginId(Authentication authentication) {
		String userId = authentication.getName();
		UserInfoEntity user = userInfoRepository.findByLoginId(userId).orElseThrow();
		return user.getId();
	}

	// 保存したデータを取得
	public void setMenuData(Model model, Integer loginId) {
		//		ラベルを取得
		List<StudyLabelEntity> labelList = labelService.getLabels(loginId);
		model.addAttribute("labelList", labelList);

		String message = AppUtil.getMessage(messageSource, MsgConstant.DATA_LABEL_ERROR);
		model.addAttribute("errorMsg", message);

		//		勉強記録を取得
		List<Study_recordEntity> studyList = recordService.getRecords(loginId);

		Map<Integer, List<StudyLabelEntity>> labelMap = new HashMap<>();
		for (Study_recordEntity study : studyList) {
			List<StudyLabelEntity> labels = recordService.getLabelsByRecordId(study.getId());
			labelMap.put(study.getId(), labels);
		}

		model.addAttribute("studyList", studyList);
		model.addAttribute("labelMap", labelMap);

		model.addAttribute("tomorrow", LocalDate.now().plusDays(1));

	}

	public void setDate(Model model) {
		LocalDate today = LocalDate.now();
		model.addAttribute("today", today);
		model.addAttribute("yesterday", today.minusDays(1));
		model.addAttribute("tomorrow", today.plusDays(1));
	}
}
