package com.shy.db.service;

import com.shy.db.entity.XhySetupChecklist;

public interface SetupChecklistService {

    XhySetupChecklist getByShId(Integer shId);

    XhySetupChecklist submit(XhySetupChecklist checklist);
}
