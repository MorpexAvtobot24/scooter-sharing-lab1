package com.course.app.audit;

import org.hibernate.envers.RevisionListener;

public class RevisionAuditorListener implements RevisionListener {

    @Override
    public void newRevision(Object revisionEntity) {
        ((CustomRevisionEntity) revisionEntity).setModifiedBy(SecurityAuditorAware.currentAuditor());
    }
}
