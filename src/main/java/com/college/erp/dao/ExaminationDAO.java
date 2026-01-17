package com.college.erp.dao;

import com.college.erp.model.ExamSubject;
import com.college.erp.model.Examination;
import com.college.erp.model.GradingScale;
import com.college.erp.model.Mark;

import java.util.List;
import java.util.Optional;

public interface ExaminationDAO {
    long createExamination(Examination exam);
    List<Examination> findExaminationsBySemester(long semesterId);
    long addExamSubject(ExamSubject examSubject);
    List<ExamSubject> findExamSubjectsByExam(long examId);
    Optional<ExamSubject> findExamSubjectById(long examSubjectId);
    void saveOrUpdateMark(Mark mark);
    List<Mark> findMarksByStudentAndExam(long studentId, long examId);
    List<GradingScale> findAllGradingScales();
}
