package io.boot.fast.dao.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import io.boot.fast.dao.domain.entity.SysUserCompany;
import org.apache.ibatis.annotations.Param;

/**
 * 用户 合作商关联表 数据层
 * 
 * @author admin
 */
public interface SysUserCompanyMapper  extends BaseMapper<SysUserCompany>
{
    /**
     * 通过用户ID删除用户和合作商关联
     * 
     * @param userId 用户ID
     * @return 结果
     */
    public int deleteUserCompanyByUserId(Long userId);

    /**
     * 批量删除用户和合作商关联
     * 
     * @param ids 需要删除的数据ID
     * @return 结果
     */
    public int deleteUserCompany(Long[] ids);

    /**
     * 通过合作商ID查询合作商使用数量
     * 
     * @param companyId 合作商ID
     * @return 结果
     */
    public int countUserCompanyByCompanyId(Long companyId);

    /**
     * 新增用户合作商信息
     * 
     * @param userCompany 用户合作商列表
     * @return 结果
     */
    public int insertUserCompany(SysUserCompany userCompany);

    /**
     * 删除用户和合作商关联信息
     * 
     * @param userCompany 用户和合作商关联信息
     * @return 结果
     */
    public int deleteUserCompanyInfo(SysUserCompany userCompany);

    /**
     * 批量取消授权用户合作商
     * 
     * @param companyId 合作商ID
     * @param userIds 需要删除的用户数据ID
     * @return 结果
     */
    public int deleteUserCompanyInfos(@Param("companyId") Long companyId, @Param("userIds") Long[] userIds);
}
