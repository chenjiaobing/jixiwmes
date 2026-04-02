package com.base.sqlbuild;

import org.apache.commons.lang3.StringUtils;

import java.io.*;
import java.util.ArrayList;
import java.util.List;

public class SqlserverBuilder {

    public static void main(String[] args){
        File file = new File("D:\\zdPro\\项目文件\\睿博物流\\开发文档\\sqlserver.txt");
        BufferedReader reader = null;
        String tempString = null;
        int line =1;
        List<List<String>> tlist = new ArrayList<>();
        List<String> sqllist = new ArrayList<>();
        String headtr1 = "IF EXISTS (SELECT * FROM sys.all_objects WHERE object_id = OBJECT_ID(N'[dbo].[tablename]') AND type IN ('U'))\n" +
                "\tDROP TABLE [dbo].[tablename]\n" +
                "GO\n";
        String create1 = "CREATE TABLE [dbo].[tablename] (\n" +
                "[ID] nvarchar(36)  NOT NULL,\n" +
                "  [CREATE_BY] nvarchar(50)  NULL,\n" +
                "  [CREATE_TIME] datetime2(0)  NULL,\n" +
                "  [UPDATE_BY] nvarchar(50)   NULL,\n" +
                "  [UPDATE_TIME] datetime2(0)  NULL,\n" +
                "  [SYS_ORG_CODE] nvarchar(64)  NULL,\n" +
                "  [IS_DEL] INT DEFAULT ((0)) NOT NULL,\n" +
                "  [ATTR1] nvarchar(255)  NULL,\n" +
                "  [ATTR2] nvarchar(255)  NULL,\n" +
                "  [ATTR3] nvarchar(255)  NULL,\n" +
                "  [ATTR4] nvarchar(255)  NULL,\n" +
                "  [ATTR5] nvarchar(255)  NULL,\n" +
                "  [TENANT_ID] nvarchar(50)  NULL,\n";
        String create2 = ")\n" +
                "GO\n" +
                "\n" +
                "ALTER TABLE [dbo].[tablename] SET (LOCK_ESCALATION = TABLE)\n" +
                "GO\n";
        String columnstr1 = "\n" +
                "EXEC sp_addextendedproperty\n" +
                "'MS_Description', N'主键',\n" +
                "'SCHEMA', N'dbo',\n" +
                "'TABLE', N'tablename',\n" +
                "'COLUMN', N'id'\n" +
                "GO\n" +
                "\n" +
                "EXEC sp_addextendedproperty\n" +
                "'MS_Description', N'创建人',\n" +
                "'SCHEMA', N'dbo',\n" +
                "'TABLE', N'tablename',\n" +
                "'COLUMN', N'create_by'\n" +
                "GO\n" +
                "\n" +
                "EXEC sp_addextendedproperty\n" +
                "'MS_Description', N'创建日期',\n" +
                "'SCHEMA', N'dbo',\n" +
                "'TABLE', N'tablename',\n" +
                "'COLUMN', N'create_time'\n" +
                "GO\n" +
                "\n" +
                "EXEC sp_addextendedproperty\n" +
                "'MS_Description', N'更新人',\n" +
                "'SCHEMA', N'dbo',\n" +
                "'TABLE', N'tablename',\n" +
                "'COLUMN', N'update_by'\n" +
                "GO\n" +
                "\n" +
                "EXEC sp_addextendedproperty\n" +
                "'MS_Description', N'更新日期',\n" +
                "'SCHEMA', N'dbo',\n" +
                "'TABLE', N'tablename',\n" +
                "'COLUMN', N'update_time'\n" +
                "GO\n" +
                "\n" +
                "EXEC sp_addextendedproperty\n" +
                "'MS_Description', N'所属部门',\n" +
                "'SCHEMA', N'dbo',\n" +
                "'TABLE', N'tablename',\n" +
                "'COLUMN', N'sys_org_code'\n" +
                "GO\n\n" +
                "EXEC sp_addextendedproperty\n" +
                "'MS_Description', N'租户字段',\n" +
                "'SCHEMA', N'dbo',\n" +
                "'TABLE', N'tablename',\n" +
                "'COLUMN', N'tenant_id'\n" +
                "GO\n\n"+
                "EXEC sp_addextendedproperty\n" +
                "'MS_Description', N'逻辑删除',\n" +
                "'SCHEMA', N'dbo',\n" +
                "'TABLE', N'tablename',\n" +
                "'COLUMN', N'is_del'\n" +
                "GO\n\n"+
                "EXEC sp_addextendedproperty\n" +
                "'MS_Description', N'备用1',\n" +
                "'SCHEMA', N'dbo',\n" +
                "'TABLE', N'tablename',\n" +
                "'COLUMN', N'attr1'\n" +
                "GO\n\n"+
                "EXEC sp_addextendedproperty\n" +
                "'MS_Description', N'备用2',\n" +
                "'SCHEMA', N'dbo',\n" +
                "'TABLE', N'tablename',\n" +
                "'COLUMN', N'attr2'\n" +
                "GO\n\n"+
                "EXEC sp_addextendedproperty\n" +
                "'MS_Description', N'备用3',\n" +
                "'SCHEMA', N'dbo',\n" +
                "'TABLE', N'tablename',\n" +
                "'COLUMN', N'attr3'\n" +
                "GO\n\n"+
                "EXEC sp_addextendedproperty\n" +
                "'MS_Description', N'备用4',\n" +
                "'SCHEMA', N'dbo',\n" +
                "'TABLE', N'tablename',\n" +
                "'COLUMN', N'attr4'\n" +
                "GO\n\n"+
                "EXEC sp_addextendedproperty\n" +
                "'MS_Description', N'备用5',\n" +
                "'SCHEMA', N'dbo',\n" +
                "'TABLE', N'tablename',\n" +
                "'COLUMN', N'attr5'\n" +
                "GO\n\n";
        String columnstr = "  [columnname] datatype  NULL,\n";
        String tablestr = "EXEC sp_addextendedproperty\n" +
                "'MS_Description', N'tabletitle',\n" +
                "'SCHEMA', N'dbo',\n" +
                "'TABLE', N'tablename',\n" +
                "null, null\n" +
                "GO\n";
        String titlestr = "EXEC sp_addextendedproperty\n" +
                "'MS_Description', N'columntitle',\n" +
                "'SCHEMA', N'dbo',\n" +
                "'TABLE', N'tablename',\n" +
                "'COLUMN', N'columnname'\n" +
                "GO\n\n";
        String pkstr = "ALTER TABLE [dbo].[tablename] ADD CONSTRAINT [PK_tablename] PRIMARY KEY CLUSTERED ([ID])\n" +
                "WITH (PAD_INDEX = OFF, STATISTICS_NORECOMPUTE = OFF, IGNORE_DUP_KEY = OFF, ALLOW_ROW_LOCKS = ON, ALLOW_PAGE_LOCKS = ON)  \n" +
                "ON [PRIMARY]\n" +
                "GO\n";
        try {
            System.out.println("以行为单位读取文件内容，一次读一整行：");
            FileWriter fw = new FileWriter("D:\\zdPro\\项目文件\\睿博物流\\开发文档\\sqlserver_create.txt");
            reader = new BufferedReader(new InputStreamReader(new FileInputStream(file),"gbk"));
            List<sqlserverbo> tablelist = new ArrayList<>();
            sqlserverbo bo = null;
            List<sqlserverListBo> list1 = new ArrayList<>();
            while ((tempString = reader.readLine()) != null) {
                if(StringUtils.isEmpty(tempString.trim())){
                    //空行跳过
                    continue;
                }
                String[] tmp = tempString.split("\t");
                System.out.println(tempString);
                if("table".equals(tmp[1])){
                    if(bo!=null && bo.getTable() != null){
                        bo.setColumnlist(list1);
                        tablelist.add(bo);
                    }
                    bo = new sqlserverbo();
                    list1 = new ArrayList<>();
                    bo.setTable(tmp[0]);
                }else if("tablename".equals(tmp[1])){
                    bo.setTablename(tmp[0]);
                }else{
                    sqlserverListBo column = new sqlserverListBo();
                    column.setColumn(tmp[1]);
                    column.setColumnTitle(tmp[0]);
                    column.setDatatype(tmp[2]);
                    list1.add(column);
                }
            }
            if(bo!=null && bo.getTable() != null){
                bo.setColumnlist(list1);
                tablelist.add(bo);
            }

            for(sqlserverbo bo1 : tablelist){
                String tmp1 = "";
                String tablename = bo1.getTablename().toUpperCase();
                List<sqlserverListBo> list = bo1.getColumnlist();
                tmp1+=headtr1.replace("tablename",tablename);
                tmp1+=create1.replace("tablename",tablename);
                for(sqlserverListBo cbo : list){
                    tmp1+=columnstr.replace("columnname",cbo.getColumn().toUpperCase()).replace("datatype",cbo.getDatatype().toUpperCase());
                }
                tmp1.substring(0,tmp1.length()-2);
                tmp1+=create2.replace("tablename",tablename);
                tmp1+=tablestr.replace("tablename",tablename).replace("tabletitle",bo1.getTable());
                tmp1+=columnstr1.replace("tablename",tablename);
                for(sqlserverListBo cbo : list){
                    tmp1+=titlestr.replace("tablename",tablename).replace("columnname",cbo.getColumn().toUpperCase()).
                            replace("columntitle",cbo.getColumnTitle().toUpperCase());
                }
                tmp1+=pkstr.replace("tablename",tablename);
                fw.write(tmp1);
                fw.write("\n");
            }
            fw.close();
            reader.close();
        } catch (Exception e) {
            // TODO Auto-generated catch block
            e.printStackTrace();
        }
    }
}
