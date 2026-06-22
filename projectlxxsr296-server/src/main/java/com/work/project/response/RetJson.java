package com.work.project.response;

public class RetJson<T> {
    private int errcode;
    private String errmsg;
    private T retobj;

    public RetJson(int errcode, String errmsg, T retobj) {
        this.errcode = errcode;
        this.errmsg = errmsg;
        this.retobj = retobj;
    }


    public int getErrcode() {
        return errcode;
    }

    public void setErrcode(int errcode) {
        this.errcode = errcode;
    }

    public String getErrmsg() {
        return errmsg;
    }

    public void setErrmsg(String errmsg) {
        this.errmsg = errmsg;
    }

    public T getRetobj() {
        return retobj;
    }

    public void setRetobj(T retobj) {
        this.retobj = retobj;
    }
}
