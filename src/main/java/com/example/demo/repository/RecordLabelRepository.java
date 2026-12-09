package com.example.demo.repository;

import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;

import com.example.demo.entity.RecordLabelEntity;
import com.example.demo.entity.RecordLabelId;

public interface RecordLabelRepository extends JpaRepository<RecordLabelEntity, RecordLabelId> {
	void deleteById_RecordId(Integer recordId);

	//	コントローラーにデータを返さなくていい処理だから void にしている
	void deleteById_StudyId(Integer studyId);

	List<RecordLabelEntity> findById_RecordId(Integer recordId);
	//	リストで洗濯したラベルを中間テーブルから引っ張ってくる
}
