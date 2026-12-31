package com.paysmart.domain.contracts;

import com.paysmart.domain.model.Transaction;

/**
 * Template method fixing execution order: validate -> apply -> record.
 */
public abstract class AbstractTransaction {
    public final Transaction execute() {
        doValidate();
        return doApply();
    }

    protected abstract void doValidate();
    protected abstract Transaction doApply();
}