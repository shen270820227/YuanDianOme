/**
 * ome 模块，承载小鲜管家云端业务。
 *
 * 1. Controller URL：以 /ome/ 开头，避免和其它 Module 冲突
 * 2. DataObject 表名：以 ome_ 开头，方便在数据库中区分
 * 3. 模块化单体边界：family / device / perception / pipeline / inventory /
 *    clarify / decision / voice / commerce / guard / report / subscription / event
 */
package cn.iocoder.yudao.module.ome;
