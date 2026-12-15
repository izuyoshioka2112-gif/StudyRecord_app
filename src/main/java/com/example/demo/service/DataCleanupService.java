package com.example.demo.service;

import java.time.LocalDate;

import org.springframework.stereotype.Service;

import lombok.RequiredArgsConstructor;

@Service
@RequiredArgsConstructor
public class DataCleanupService {
	private final StudyRecordService studyRecordService;
	private final ReviewService reviewService;

	public void oldDataReview() {
		LocalDate limitDate = LocalDate.now().minusDays(90);
		reviewService.deleteOldReviews(limitDate);
	}

	public void oldDataRecord() {
		LocalDate limitDate = LocalDate.now().minusDays(30);
		studyRecordService.deleteOldRecords(limitDate);
	}

}
