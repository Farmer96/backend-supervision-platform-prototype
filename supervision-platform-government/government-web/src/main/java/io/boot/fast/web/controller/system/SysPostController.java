//package io.boot.fast.web.controller.system;
//
//import io.boot.fast.common.annotation.Log;
//import io.boot.fast.common.constant.UserConstants;
//import io.boot.fast.common.domain.R;
//import io.boot.fast.common.domain.page.PageResult;
//import io.boot.fast.common.enums.BusinessType;
//import io.boot.fast.common.utils.poi.ExcelUtil;
//import io.boot.fast.framework.web.controller.BaseController;
//import io.boot.fast.dao.domain.entity.SysPost;
//import io.boot.fast.services.service.ISysPostService;
//import io.swagger.annotations.Api;
//import io.swagger.annotations.ApiOperation;
//import org.springframework.beans.factory.annotation.Autowired;
//import org.springframework.security.access.prepost.PreAuthorize;
//import org.springframework.validation.annotation.Validated;
//import org.springframework.web.bind.annotation.*;
//
//import java.util.List;
//
///**
// * 岗位信息操作处理
// *
// * @author admin
// */
//@RestController
//@RequestMapping("/system/post")
//@Api(tags = "岗位管理")
//public class SysPostController extends BaseController {
//    @Autowired
//    private ISysPostService postService;
//
//    /**
//     * 获取岗位列表
//     */
//    //@PreAuthorize("@ss.hasPermi('system:post:list')")
//    @GetMapping("/list")
//    @ApiOperation("获取岗位列表")
//    public R<PageResult<SysPost>> list(SysPost post) {
//        startPage();
//        List<SysPost> list = postService.selectPostList(post);
//        return toPage(list);
//    }
//
//    @Log(title = "岗位管理", businessType = BusinessType.EXPORT)
//    //@PreAuthorize("@ss.hasPermi('system:post:export')")
//    @GetMapping("/export")
//    @ApiOperation("导出岗位")
//    public R<String> export(SysPost post) {
//        List<SysPost> list = postService.selectPostList(post);
//        ExcelUtil<SysPost> util = new ExcelUtil<SysPost>(SysPost.class);
//        return util.exportExcel(list, "岗位数据");
//    }
//
//    /**
//     * 根据岗位编号获取详细信息
//     */
//    //@PreAuthorize("@ss.hasPermi('system:post:query')")
//    @GetMapping(value = "/{postId}")
//    @ApiOperation("根据岗位编号获取详细信息")
//    public R<SysPost> getInfo(@PathVariable Long postId) {
//        return R.success(postService.selectPostById(postId));
//    }
//
//    /**
//     * 新增岗位
//     */
//    //@PreAuthorize("@ss.hasPermi('system:post:add')")
//    @Log(title = "岗位管理", businessType = BusinessType.INSERT)
//    @PostMapping
//    @ApiOperation("新增岗位")
//    public R<?> add(@Validated @RequestBody SysPost post) {
//        if (UserConstants.NOT_UNIQUE.equals(postService.checkPostNameUnique(post))) {
//            return R.error("新增岗位'" + post.getPostName() + "'失败，岗位名称已存在");
//        } else if (UserConstants.NOT_UNIQUE.equals(postService.checkPostCodeUnique(post))) {
//            return R.error("新增岗位'" + post.getPostName() + "'失败，岗位编码已存在");
//        }
//        post.setCreator(getUsername());
//        post.setCreatorId(getUserId());
//        return toResult(postService.insertPost(post));
//    }
//
//    /**
//     * 修改岗位
//     */
//    //@PreAuthorize("@ss.hasPermi('system:post:edit')")
//    @Log(title = "岗位管理", businessType = BusinessType.UPDATE)
//    @PutMapping
//    @ApiOperation("修改岗位")
//    public R<?> edit(@Validated @RequestBody SysPost post) {
//        if (UserConstants.NOT_UNIQUE.equals(postService.checkPostNameUnique(post))) {
//            return R.error("修改岗位'" + post.getPostName() + "'失败，岗位名称已存在");
//        } else if (UserConstants.NOT_UNIQUE.equals(postService.checkPostCodeUnique(post))) {
//            return R.error("修改岗位'" + post.getPostName() + "'失败，岗位编码已存在");
//        }
//        post.setUpdater(getUsername());
//        post.setUpdaterId(getUserId());
//        return toResult(postService.updatePost(post));
//    }
//
//    /**
//     * 删除岗位
//     */
//    //@PreAuthorize("@ss.hasPermi('system:post:remove')")
//    @Log(title = "岗位管理", businessType = BusinessType.DELETE)
//    @DeleteMapping("/{postIds}")
//    @ApiOperation("删除岗位")
//    public R<?> remove(@PathVariable Long[] postIds) {
//        return toResult(postService.deletePostByIds(postIds));
//    }
//
//    /**
//     * 获取岗位选择框列表
//     */
//    @GetMapping("/optionselect")
//    @ApiOperation("获取岗位选择框列表")
//    public R<List<SysPost>> optionselect() {
//        List<SysPost> posts = postService.selectPostAll();
//        return R.success(posts);
//    }
//}
