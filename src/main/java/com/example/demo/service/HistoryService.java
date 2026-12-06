package com.example.demo.service;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

import org.springframework.stereotype.Service;
import org.springframework.ui.Model;

import com.example.demo.entity.StudyLabelEntity;
import com.example.demo.entity.StudyReviewEntity;

import lombok.RequiredArgsConstructor;

@Service
@RequiredArgsConstructor
public class HistoryService {

	private final ReviewService reviewService;

	public void setMenuData(Model model, Integer loginId) {

//		振り返り一覧
		List<StudyReviewEntity> studyList = reviewService.getReviews(loginId);

		Map<Integer, List<StudyLabelEntity>> labelMap = new HashMap<>();
		for (StudyReviewEntity study : studyList) {
			List<StudyLabelEntity> labels = reviewService.getLabels(study.getId());
			if (labels == null) {
				labels = List.of();
			}
			labelMap.put(study.getId(), labels);
		}

		model.addAttribute("studyList", studyList);
		model.addAttribute("labelMap", labelMap);

	}

}
