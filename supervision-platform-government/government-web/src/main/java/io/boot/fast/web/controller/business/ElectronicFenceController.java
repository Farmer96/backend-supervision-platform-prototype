package io.boot.fast.web.controller.business;


import com.baomidou.mybatisplus.core.toolkit.Wrappers;
import io.boot.fast.api.government.ElectronicFenceApi;
import io.boot.fast.api.government.model.req.ElectronicFencePushReq;
import io.boot.fast.common.annotation.Log;
import io.boot.fast.common.domain.R;
import io.boot.fast.common.domain.page.PageResult;
import io.boot.fast.common.enums.CompanyType;
import io.boot.fast.common.enums.FenceTypeEnum;
import io.boot.fast.common.enums.OperateType;
import io.boot.fast.dao.domain.dto.FenceFileUploadRequest;
import io.boot.fast.dao.domain.dto.QueryCompanyInfoDto;
import io.boot.fast.dao.domain.dto.QueryElectronicFenceDto;
import io.boot.fast.dao.domain.entity.BaseArea;
import io.boot.fast.dao.domain.entity.CompanyInfo;
import io.boot.fast.dao.domain.entity.ElectronicFence;
import io.boot.fast.dao.domain.vo.ElectronicFenceStatisticsVo;
import io.boot.fast.dao.domain.vo.FenceDataStatisticsVo;
import io.boot.fast.dao.domain.vo.FenceProvinceAreaCountVo;
import io.boot.fast.dao.mapper.BaseAreaMapper;
import io.boot.fast.framework.filter.RepeatedlyRequestWrapper;
import io.boot.fast.framework.web.controller.BaseController;
import io.boot.fast.services.feign.CompanyInfoContext;
import io.boot.fast.services.feign.client.CompanyElectronicFenceClient;
import io.boot.fast.services.service.ICompanyInfoService;
import io.boot.fast.services.service.IElectronicFenceService;
import io.swagger.annotations.*;
import org.apache.commons.collections4.CollectionUtils;
import org.apache.commons.lang3.StringUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.redis.core.RedisTemplate;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import javax.servlet.ServletException;
import javax.servlet.http.HttpServletRequest;
import javax.validation.Valid;
import java.io.IOException;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.concurrent.TimeUnit;
import java.util.stream.Collectors;

@RestController
@Api(tags = "电子围栏列表")
@RequestMapping("/business/electronicFence")
public class ElectronicFenceController extends BaseController implements ElectronicFenceApi {
    @Autowired
    private IElectronicFenceService electronicFenceService;
    @Autowired
    private CompanyElectronicFenceClient companyElectronicFenceClient;
    @Autowired
    private ICompanyInfoService icompanyInfoService;
    @Autowired
    private BaseAreaMapper baseAreaMapper;
    @Autowired
    private RedisTemplate<String, String> redisTemplate;

    @GetMapping("/selectList")
    @ApiOperation("获取电子围栏列表")
    @PreAuthorize("@ss.hasPermi('business:electronicFence')")
    public R<PageResult<ElectronicFence>> selectList(QueryElectronicFenceDto queryElectronicFenceDto) {
        if (StringUtils.isNotBlank(queryElectronicFenceDto.getFenceCityCode())) {
            List<BaseArea> areaList = baseAreaMapper.selectList(Wrappers.lambdaQuery(BaseArea.class)
                    .like(BaseArea::getRootPath, queryElectronicFenceDto.getFenceCityCode())
                    .select(BaseArea::getAreaCode));
            Set<String> cityCodeSet = areaList.stream().map(BaseArea::getAreaCode).collect(Collectors.toSet());
            if (CollectionUtils.isEmpty(cityCodeSet)) {
                cityCodeSet.add("-1");
            }
            queryElectronicFenceDto.setFenceCityCode(null);
            queryElectronicFenceDto.setCityCodeSet(cityCodeSet);
        }
        startPage();
        List<ElectronicFence> list = electronicFenceService.selectList(queryElectronicFenceDto);
        return toPage(list);
    }

    @GetMapping("/fenceStatistics")
    @ApiImplicitParams({
            @ApiImplicitParam(name = "companyId", value = "企业ID", dataTypeClass = Long.class, required = true, paramType = "query"),
            @ApiImplicitParam(name = "fenceType", value = "围栏类型", dataTypeClass = Integer.class, required = true, paramType = "query")
    })
    @ApiOperation("围栏数据统计,统计围栏数量,面积,占比")
    @PreAuthorize("@ss.hasPermi('business:electronicFence')")
    public R<FenceDataStatisticsVo> fenceStatistics(@RequestParam("companyId") Long companyId, @RequestParam("fenceType") Integer fenceType) {
        return electronicFenceService.fenceStatistics(companyId, null, fenceType);
    }

    /**
     * 围栏省市区域面积数量统计
     *
     * @return
     */
    @GetMapping("/fenceProvinceAreaCountList")
    @ApiImplicitParams({
            @ApiImplicitParam(name = "companyId", value = "企业ID", dataTypeClass = Long.class, required = true, paramType = "query"),
            @ApiImplicitParam(name = "areaCode", value = "区域ID", dataTypeClass = String.class, required = false, paramType = "query"),
            @ApiImplicitParam(name = "fenceType", value = "围栏类型", dataTypeClass = Integer.class, required = true, paramType = "query"),
            @ApiImplicitParam(name = "startTime", value = "开始时间,格式:yyyy-MM-dd", dataTypeClass = LocalDateTime.class, required = false, paramType = "query"),
            @ApiImplicitParam(name = "endTime", value = "结束时间,格式:yyyy-MM-dd", dataTypeClass = LocalDateTime.class, required = false, paramType = "query")
    })
    @ApiOperation("围栏省市区域面积数量统计")
    @PreAuthorize("@ss.hasPermi('business:electronicFence')")
    public R<FenceProvinceAreaCountVo> fenceProvinceAreaCountList(@RequestParam("companyId") Long companyId,
                                                                  @RequestParam(value = "areaCode", required = false) String areaCode,
                                                                  @RequestParam(value = "fenceType", required = true) Integer fenceType,
                                                                  @RequestParam(value = "startTime", required = false) LocalDateTime startTime,
                                                                  @RequestParam(value = "endTime", required = false) LocalDateTime endTime
    ) {
        return electronicFenceService.fenceProvinceAreaCountList(companyId, areaCode, fenceType, startTime, endTime);
    }

    @Override
    @Log(title = "电子围栏上传接口", businessType = OperateType.UPDATE)
    @PostMapping("/electronicFencePush")
    @ApiOperation("电子围栏上传接口")
    public R<Void> electronicFencePush(@RequestBody ElectronicFencePushReq electronicFencePushReq) {
        electronicFencePushReq.setCompanyId(getCompanyId());
        electronicFencePushReq.getFenceFileList().forEach(electronicFenceFile -> {
            electronicFenceFile.setCompanyId(getCompanyId());
        });
        R<Void> electronicFenceR = electronicFenceService.electronicFencePush(electronicFencePushReq);
        return electronicFenceR;
    }

    @Log(title = "新建政府电子围栏", businessType = OperateType.UPDATE)
    @PostMapping("/electronicFenceAdd")
    @ApiOperation("新建政府电子围栏")
    public R<Void> electronicFenceAdd(@RequestBody ElectronicFencePushReq electronicFencePushReq) {
        // 判断围栏是否已存在
        electronicFencePushReq.setFenceType(FenceTypeEnum.GOVWL.getIntCode());
        electronicFencePushReq.setCompanyId(0L);
        electronicFencePushReq.setUsableFlag(1);
        ElectronicFence fence = electronicFenceService.detailsByFenceCode(null, electronicFencePushReq.getFenceCode());
        if (fence != null) {
            return R.error("围栏编码已存在");
        }
        electronicFencePushReq.setFenceType(FenceTypeEnum.GOVWL.getIntCode());

        return electronicFenceService.electronicFencePush(electronicFencePushReq);
    }


    @Log(title = "电子围栏批量修改接口", businessType = OperateType.UPDATE)
    @PostMapping("/electronicFenceUpdates")
    @ApiOperation("电子围栏批量修改接口")
    public R<Void> electronicFenceUpdates(@RequestBody List<ElectronicFence> electronicFenceList) {
        return electronicFenceService.electronicFenceUpdates(electronicFenceList);
    }

    @GetMapping("/govCloseAllFence")
    @ApiOperation("关闭所有围栏-内部使用")
    @Override
    public R<Void> closeAllFence(@RequestParam(value = "fenceType", required = false) String fenceType) {
        Long companyId = getCompanyId();
        return electronicFenceService.closeAllFenceByCompany(companyId, fenceType);
    }

    @GetMapping("/govCloseFence")
    @ApiOperation("关闭围栏接口-内部使用")
    @Override
    public R<Void> closeFence(@RequestParam(value = "fenceCode", required = false) String fenceCode) {
        Long companyId = getCompanyId();
        return electronicFenceService.closeFenceByCompany(companyId, fenceCode);
    }

    @GetMapping("/govOpenFence")
    @ApiOperation("开启围栏接口-内部使用")
    @Override
    public R<Void> openFence(@RequestParam("fenceCode") String fenceCode) {
        Long companyId = getCompanyId();
        return electronicFenceService.openFenceByCompany(companyId, fenceCode);
    }

    /**
     * 查询所有企业的围栏数据
     *
     * @param queryCompanyInfoDto
     * @return
     */
    @GetMapping("/queryFenceCompanyList")
    @ApiOperation("查询所有企业的围栏数据")
    @PreAuthorize("@ss.hasPermi('business:electronicFence')")
    public R<PageResult<ElectronicFenceStatisticsVo>> queryFenceCompanyList(QueryCompanyInfoDto queryCompanyInfoDto) {
        startPage();
        List<ElectronicFenceStatisticsVo> list = electronicFenceService.queryFenceCompanyList(queryCompanyInfoDto);
        return toPage(list);
    }

    /**
     * 围栏统计
     *
     * @return
     */
    @GetMapping("/electronicFenceStatistics")
    @ApiImplicitParams({
            @ApiImplicitParam(name = "companyId", value = "企业ID", dataTypeClass = Long.class, required = true, paramType = "query"),
            @ApiImplicitParam(name = "fenceType", value = "围栏类型", dataTypeClass = Integer.class, required = true, paramType = "query")
    })
    @ApiOperation("围栏统计")
    @PreAuthorize("@ss.hasPermi('business:electronicFence')")
    public R<ElectronicFenceStatisticsVo> electronicFenceStatistics(@RequestParam("companyId") Long companyId, @RequestParam("fenceType") Integer fenceType) {
        return R.success(electronicFenceService.electronicFenceStatistics(null, fenceType));
    }

    /**
     * 围栏审批列表
     *
     * @param queryElectronicFenceDto
     * @return
     */
    @GetMapping("/fenceApproveList")
    @ApiOperation("围栏审批列表")
    @PreAuthorize("@ss.hasPermi('business:electronicFence')")
    public R<PageResult<ElectronicFence>> fenceApproveList(QueryElectronicFenceDto queryElectronicFenceDto) {
        startPage();
        List<ElectronicFence> list = electronicFenceService.fenceApproveList(queryElectronicFenceDto, getLoginUser());
        return toPage(list);
    }

    @GetMapping("/detailsByFenceId")
    @ApiImplicitParam(name = "fenceId", value = "围栏Id", dataTypeClass = Long.class, required = true, paramType = "query")
    @ApiOperation("根据围栏Id查询围栏详情接口")
    @PreAuthorize("@ss.hasPermi('business:electronicFence')")
    public R<ElectronicFence> detailsByFenceId(@RequestParam("fenceId") Long fenceId) {
        return R.success(electronicFenceService.detailsByFenceId(fenceId, getLoginUser()));
    }

    /**
     * 根据围栏编号查询围栏详情接口
     *
     * @param fenceCode 围栏编号
     * @return
     */
    @GetMapping("/detailsByFenceCode")
    @ApiOperation("根据围栏编号查询围栏详情接口")
    @PreAuthorize("@ss.hasPermi('business:electronicFence')")
    @ApiImplicitParam(name = "fenceCode", value = "围栏编号", dataTypeClass = String.class, required = true, paramType = "query")
    public R<ElectronicFence> detailsByFenceCode(@RequestParam("fenceCode") String fenceCode) {
        return R.success(electronicFenceService.detailsByFenceCode(null, fenceCode));
    }


    @GetMapping("/closeAllFence")
    @ApiImplicitParams({
            @ApiImplicitParam(name = "companyId", value = "企业ID", dataTypeClass = Long.class, required = false, paramType = "query"),
            @ApiImplicitParam(name = "fenceType", value = "围栏类型", dataTypeClass = String.class, required = false, paramType = "query")}
    )
    @ApiOperation("关闭所有围栏")
    @PreAuthorize("@ss.hasPermi('business:electronicFence')")
    public R<Void> closeAllFence(@RequestParam("companyId") Long companyId, @RequestParam(value = "fenceType", required = false) String fenceType,
                                 @RequestParam(value = "captcha", required = false) String captcha,
                                 @RequestParam(value = "captchaToken", required = false) String captchaToken) {
        validCaptcha(captcha, captchaToken);
        R<Void> voidR = electronicFenceService.closeAllFence(companyId, fenceType);
        if (voidR.isSuccess()) {
            try {
                QueryCompanyInfoDto companyInfoDto = new QueryCompanyInfoDto();
                companyInfoDto.setCompanyType(CompanyType.CAR.getCode());
                List<CompanyInfo> companyInfoList = icompanyInfoService.queryCompanyList(companyInfoDto);
                if (CollectionUtils.isNotEmpty(companyInfoList)) {
                    for (CompanyInfo companyInfo : companyInfoList) {
                        CompanyInfoContext.setCompanyInfo(companyInfo);
                        companyElectronicFenceClient.closeAllFenceWithoutCaptcha(fenceType);
                    }
                }
            } finally {
                CompanyInfoContext.removeCompanyInfo();
            }
        }
        return voidR;
    }

    private void validCaptcha(String captcha, String captchaToken) {

        if (StringUtils.isEmpty(captcha)) {
            throw new SecurityException("验证码不能为空");
        }

        // 4. 从Redis获取存储的验证码
        String storedCaptcha = redisTemplate.opsForValue().get("captcha:" + captchaToken);

        // 5. 检查验证码是否存在
        if (storedCaptcha == null) {
            throw new SecurityException("验证码已过期，请刷新");
        }

        // 6. 验证验证码
        if (!storedCaptcha.equalsIgnoreCase(captcha)) {
            // 验证码错误时进行频率限制
            String rateKey = "captcha_rate:" + captchaToken;
            Long count = redisTemplate.opsForValue().increment(rateKey, 1);
            if (count != null && count == 1) {
                redisTemplate.expire(rateKey, 1, TimeUnit.MINUTES);
            }
            if (count != null && count > 3) {
                throw new SecurityException("操作过于频繁，请稍后再试");
            }
            throw new SecurityException("验证码错误");
        }

        // 7. 验证成功，删除验证码
        redisTemplate.delete("captcha:" + captchaToken);

        // 8. 清除频率计数器（如果有的话）
        String rateKey = "captcha_rate:" + captchaToken;
        redisTemplate.delete(rateKey);
    }

    @Log(title = "关闭围栏接口", businessType = OperateType.UPDATE)
    @GetMapping("/closeFence")
    @ApiOperation("关闭围栏接口")
    @PreAuthorize("@ss.hasPermi('business:electronicFence')")
    public R<Void> closeFence(@RequestParam(value = "companyId", required = false) Long companyId, @RequestParam("fenceCode") String fenceCode) {
        R<Void> voidR = electronicFenceService.closeFence(companyId, fenceCode);
        if (voidR.isSuccess()) {
            try {
                QueryCompanyInfoDto companyInfoDto = new QueryCompanyInfoDto();
                companyInfoDto.setCompanyType(CompanyType.CAR.getCode());
                List<CompanyInfo> companyInfoList = icompanyInfoService.queryCompanyList(companyInfoDto);
                if (CollectionUtils.isNotEmpty(companyInfoList)) {
                    for (CompanyInfo companyInfo : companyInfoList) {
                        CompanyInfoContext.setCompanyInfo(companyInfo);
                        companyElectronicFenceClient.closeFenceByGov(fenceCode);
                    }
                }
            } finally {
                CompanyInfoContext.removeCompanyInfo();
            }
        }
        return voidR;
    }

    @GetMapping("/synFence")
    @ApiOperation("非敏感区围栏同步接口")
    @PreAuthorize("@ss.hasPermi('business:electronicFence')")
    public R<Void> synFence() {
        return electronicFenceService.synFence();
    }

    @Log(title = "电子围栏", businessType = OperateType.UPDATE)
    @GetMapping("/validTimeSetting")
    @ApiOperation("非敏感区围栏设置")
    @PreAuthorize("@ss.hasPermi('business:electronicFence')")
    @ApiImplicitParams({
            @ApiImplicitParam(name = "companyCodes", value = "企业code,多个逗号隔开", dataTypeClass = String.class, required = true, paramType = "query"),
            @ApiImplicitParam(name = "startTime", value = "有效开始时间", dataTypeClass = LocalDateTime.class, required = false, paramType = "query"),
            @ApiImplicitParam(name = "endTime", value = "有效结束时间", dataTypeClass = LocalDateTime.class, required = false, paramType = "query"),
            @ApiImplicitParam(name = "fenceCode", value = "围栏Code", dataTypeClass = String.class, required = true, paramType = "query")}
    )
    public R<Boolean> validTimeSetting(@RequestParam("companyCodes") String companyCodes,
                                       @RequestParam(value = "startTime", required = false) LocalDateTime startTime,
                                       @RequestParam(value = "endTime", required = false) LocalDateTime endTime,
                                       @RequestParam("fenceCode") String fenceCode) {
        return electronicFenceService.validTimeSetting(companyCodes, startTime, endTime, fenceCode);

    }

    @Log(title = "开启围栏接口", businessType = OperateType.UPDATE)
    @GetMapping("/openFence")
    @ApiOperation("开启围栏接口")
    @PreAuthorize("@ss.hasPermi('business:electronicFence')")
    public R<Void> openFence(@RequestParam("companyId") Long companyId, @RequestParam("fenceCode") String fenceCode) {
        R<Void> voidR = electronicFenceService.openFence(companyId, fenceCode);
        if (voidR.isSuccess()) {
            try {
                QueryCompanyInfoDto companyInfoDto = new QueryCompanyInfoDto();
                companyInfoDto.setCompanyType(CompanyType.CAR.getCode());
                List<CompanyInfo> companyInfoList = icompanyInfoService.queryCompanyList(companyInfoDto);
                if (CollectionUtils.isNotEmpty(companyInfoList)) {
                    for (CompanyInfo companyInfo : companyInfoList) {
                        CompanyInfoContext.setCompanyInfo(companyInfo);
                        companyElectronicFenceClient.openFenceByGov(fenceCode);
                    }
                }
            } finally {
                CompanyInfoContext.removeCompanyInfo();
            }
        }
        return voidR;
    }

    /**
     *
     * 导入电子围栏文件
     */
    @PostMapping("/inputTaskFenceFile")
    @ApiOperation("导入电子围栏文件")
    @PreAuthorize("@ss.hasPermi('business:electronicFence')")
    public R<List<ElectronicFence>> uploadFenceFile(
            @ApiParam(value = "文件上传请求", required = true)
            @Valid @ModelAttribute FenceFileUploadRequest request, HttpServletRequest servletRequest) throws IOException, ServletException {
        RepeatedlyRequestWrapper requestWrapper = new RepeatedlyRequestWrapper(servletRequest);
        Map<String, Object> requsetMap = requestWrapper.getBodyToMap();
        String fenceName = "";
        String areaName = "";
        if (requsetMap.get("fenceName") != null) {
            fenceName = requsetMap.get("fenceName").toString();
        }
        if (requsetMap.get("areaName") != null) {
            areaName = requsetMap.get("areaName").toString();
        }
        return electronicFenceService.inputFenceFile(
                request.getFencefile(),
                fenceName,
                request.getFileType(),
                request.getAreaCode(),
                areaName
        );
    }

}
