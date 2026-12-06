package com.shy.db.abstracts.search.handler;

import com.shy.common.enums.SubjectSearchEnum;
import com.shy.common.vo.AbstractSubject;
import com.shy.db.entity.TKJob;
import com.shy.db.service.JobService;
import com.shy.db.spi.handler.SubjectSearchHandler;
import org.springframework.stereotype.Component;

import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

@Component
public class JobSearchHandler implements SubjectSearchHandler {

    private final JobService jobService;

    public JobSearchHandler(JobService jobService) {
        this.jobService = jobService;
    }

    @Override
    public Map<Long, AbstractSubject> getSubjectMap(Integer shId, List<Long> subjectIds) {
        List<Integer> ids = subjectIds.stream().map(Long::intValue).collect(Collectors.toList());
        List<TKJob> jobList = jobService.findByIds(ids);
        if (jobList == null || jobList.isEmpty()) {
            return new HashMap<>(0);
        }

        return jobList.stream().map(e -> {
            AbstractSubject subject = new AbstractSubject();
            subject.setSubjectId(Long.valueOf(e.getId()));
            subject.setSubjectName(e.getJobName());
            return subject;
        }).collect(Collectors.toMap(AbstractSubject::getSubjectId, e -> e));
    }

    @Override
    public List<AbstractSubject> getSubjectList(Integer shId, String keyword) {
        return getSubjectList(shId, keyword, false);
    }

    @Override
    public List<AbstractSubject> getSubjectList(Integer shId, String keyword, boolean externalDisplay) {
        List<TKJob> jobList = jobService.findByShId(shId, 0, 1);
        if (externalDisplay) {
            jobService.fillExternalDisplayJobName(jobList);
        }
        return jobList.stream().filter(TKJob::getAddressBookDisplay).map(e -> {
            AbstractSubject subject = new AbstractSubject();
            subject.setSubjectId(Long.valueOf(e.getId()));
            subject.setSubjectName(e.getJobName());
            return subject;
        }).collect(Collectors.toList());
    }

    @Override
    public String getDataById(Integer shId, Long dataSourceId) {
        TKJob job = jobService.findById(dataSourceId.intValue());
        return job == null ? null : job.getJobName();
    }

    @Override
    public SubjectSearchEnum searchSubject() {
        return SubjectSearchEnum.JOB_SEARCH;
    }
}
