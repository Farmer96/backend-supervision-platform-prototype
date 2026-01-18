package io.boot.fast.web;

import io.swagger.annotations.Api;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@Api(tags = "结果上报")
@RequestMapping("/business/archivedReportInfo")
public class ArchivedReportInfoController {
}
