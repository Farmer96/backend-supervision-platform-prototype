package io.boot.fast.web.controller.common;

import io.boot.fast.common.annotation.NoAuthRequited;
import io.boot.fast.common.domain.R;
import io.boot.fast.framework.web.controller.BaseController;
import io.boot.fast.services.domain.vo.basearea.AreaTree;
import io.boot.fast.services.domain.vo.basearea.AreaVo;
import io.boot.fast.services.service.IBaseAreaService;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RestController;

import javax.annotation.Resource;
import java.util.List;

/**
 * @author qq
 */
@RestController
public class BaseAreaController extends BaseController {

    @Resource
    private IBaseAreaService baseAreaService;

    @GetMapping("/area")
    @NoAuthRequited
    public R<List<AreaTree>> getAreaTree() {
        return R.success(baseAreaService.getAreaTree());
    }

    @GetMapping("/area/{parentCode}")
    @NoAuthRequited
    public R<List<AreaVo>> getAreaList(@PathVariable String parentCode) {
        return R.success(baseAreaService.getAreaList(parentCode));
    }
}
