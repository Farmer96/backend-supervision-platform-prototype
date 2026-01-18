
package io.boot.fast.web.controller.business;

import io.boot.fast.common.domain.R;
import io.boot.fast.common.enums.ManagementStandard;
import io.boot.fast.common.enums.StandardCategory;
import io.boot.fast.common.enums.WorkStandard;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiOperation;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import java.util.stream.Collectors;

@RestController
@Api(tags = "标准配置")
@RequestMapping("/business/standard-config")
public class StandardConfigController {

    @ApiOperation("根据分类编码获取类型列表")
    @GetMapping("/types")
    public R<List<String>> getTypesByCategory(@RequestParam Integer categoryCode) {
        List<String> types;
        switch (categoryCode) {
            case 1:
                types = Arrays.stream(StandardCategory.values())
                        .map(StandardCategory::getLabel)
                        .collect(Collectors.toList());
                break;
            case 2:
                types = Arrays.stream(ManagementStandard.values())
                        .map(ManagementStandard::getLabel)
                        .collect(Collectors.toList());
                break;
            case 3:
                types = Arrays.stream(WorkStandard.values())
                        .map(WorkStandard::getLabel)
                        .collect(Collectors.toList());
                break;
            default:
                types = new ArrayList<>();
        }

        return R.success(types);
    }
}
