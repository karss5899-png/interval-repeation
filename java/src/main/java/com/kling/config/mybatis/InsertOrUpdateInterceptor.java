package com.kling.config.mybatis;

import com.baomidou.mybatisplus.extension.plugins.inner.InnerInterceptor;
import com.kling.business.pojo.po.BasePO;
import com.kling.common.context.UserContext;
import org.apache.ibatis.executor.Executor;
import org.apache.ibatis.mapping.MappedStatement;
import org.apache.ibatis.mapping.SqlCommandType;

import java.util.Date;


public class InsertOrUpdateInterceptor implements InnerInterceptor  {


    // 拦截更新/插入/删除（可选）
    @Override
    public void beforeUpdate(Executor executor, MappedStatement ms, Object parameter)  {
        SqlCommandType commandType = ms.getSqlCommandType();
        Date now = new Date();
        if (!(parameter instanceof BasePO)) {
            return;
        }
        BasePO basePO = (BasePO) parameter;
        basePO.setUpdateTime(now);
        Long userId = UserContext.getUserId();

        if (commandType == SqlCommandType.INSERT) {
            basePO.setCreateTime(now);
        }

        if (userId != null) {
            basePO.setUpdateUser(userId.toString());
            basePO.setCreateUser(userId.toString());
        }
    }

}

