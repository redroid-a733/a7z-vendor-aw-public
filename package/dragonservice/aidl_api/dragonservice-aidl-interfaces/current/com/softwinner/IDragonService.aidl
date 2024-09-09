package com.softwinner;
/* @hide */
interface IDragonService {
  String getParameter(String name);
  void setParameter(String name, String value);
  void clearParameter(String name);
}
