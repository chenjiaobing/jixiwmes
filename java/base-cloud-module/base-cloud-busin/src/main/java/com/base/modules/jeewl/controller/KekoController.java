package com.base.modules.jeewl.controller;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import java.util.Map;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.base.common.api.vo.Result;
import com.base.common.system.query.QueryGenerator;
import com.base.modules.jeewl.entity.*;
import com.base.modules.jeewl.sap.SAPGetDocUtils;
import com.base.modules.jeewl.sap.wmientity;
import com.base.modules.jeewl.service.ICkisService;
import com.base.modules.jeewl.service.ICskuService;
import com.base.modules.jeewl.service.IKekoService;

import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.base.modules.jeewl.service.IMaktService;
import lombok.extern.slf4j.Slf4j;

import com.base.common.system.base.controller.BaseController;
import org.springframework.beans.BeanUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.ModelAndView;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiOperation;
import com.base.common.aspect.annotation.AutoLog;

 /**
 * @Description: keko
 * @Author: base-boot
 * @Date:   2022-03-29
 * @Version: V1.0
 */
@Api(tags="keko")
@RestController
@RequestMapping("/jeewl/keko")
@Slf4j
public class KekoController extends BaseController<Keko, IKekoService> {
	@Autowired
	private IKekoService kekoService;
	 @Autowired
	 private ICkisService ckisService;
	 @Autowired
	 private IMaktService maktService;
	 @Autowired
	 private ICskuService cskuService;

	/**
	 * 分页列表查询
	 *
	 * @param keko
	 * @param pageNo
	 * @param pageSize
	 * @param req
	 * @return
	 */
	@AutoLog(value = "keko-分页列表查询")
	@ApiOperation(value="keko-分页列表查询", notes="keko-分页列表查询")
	@GetMapping(value = "/list")
	public Result<?> queryPageList(Keko keko,
								   @RequestParam(name="pageNo", defaultValue="1") Integer pageNo,
								   @RequestParam(name="pageSize", defaultValue="10") Integer pageSize,
								   HttpServletRequest req) {
		QueryWrapper<Keko> queryWrapper = QueryGenerator.initQueryWrapper(keko, req.getParameterMap());
		Page<Keko> page = new Page<Keko>(pageNo, pageSize);
		IPage<Keko> pageList = kekoService.page(page, queryWrapper);
		return Result.OK(pageList);
	}
	 /**
	  * 分页列表查询
	  *
	  * @param keko
	  * @param pageNo
	  * @param pageSize
	  * @param req
	  * @return
	  */
	 @AutoLog(value = "报价对比接口")
	 @ApiOperation(value="报价对比接口", notes="报价对比接口")
	 @GetMapping(value = "/listapi")
	 public Result<?> queryPageListapi(Keko keko,
									@RequestParam(name="pageNo", defaultValue="1") Integer pageNo,
									@RequestParam(name="pageSize", defaultValue="10") Integer pageSize,
									HttpServletRequest req) {
		 QueryWrapper<Keko> queryWrapper = QueryGenerator.initQueryWrapper(keko, req.getParameterMap());
		 Page<Keko> page = new Page<Keko>(pageNo, pageSize);
		 IPage<Keko> pageList = kekoService.page(page, queryWrapper);
		 IPage<KekoDto> pageListDto = new Page<>();
         List<Keko> kekos = pageList.getRecords();
		 List<KekoDto> kekoDtolist = new ArrayList<>();
		 for (Keko keko1 : kekos) {
			 KekoDto kekoDto = new KekoDto();
			 BeanUtils.copyProperties(keko1, kekoDto);
			 try{
				 //获取物料描述
				 LambdaQueryWrapper<Makt> queryWrappermakt = new LambdaQueryWrapper<>();
				 queryWrappermakt.eq(Makt::getMatnr,keko1.getMatnr());
				 Makt one = maktService.getOne(queryWrappermakt);
				 kekoDto.setMaktx(one.getMaktx());
			 }catch (Exception e){
			 }
			 try{
				 //获取CKIS
				 LambdaQueryWrapper<Ckis> queryWrapperckis = new LambdaQueryWrapper<>();
				 queryWrapperckis.eq(Ckis::getKalnr,keko1.getKalnr());
				 List<Ckis> list = ckisService.list(queryWrapperckis);
				 kekoDto.setCkisList(list);
			 }catch (Exception e){
			 }
			 kekoDtolist.add(kekoDto);
		 }
		 pageListDto.setRecords(kekoDtolist);
		 return Result.OK(pageListDto);
	 }
	/**
	 *   添加
	 *
	 * @param keko
	 * @return
	 */
	@AutoLog(value = "keko-添加")
	@ApiOperation(value="keko-添加", notes="keko-添加")
	@PostMapping(value = "/add")
	public Result<?> add(@RequestBody Keko keko) {
		kekoService.save(keko);
		return Result.OK("添加成功！");
	}

	/**
	 *  编辑
	 *
	 * @param keko
	 * @return
	 */
	@AutoLog(value = "keko-编辑")
	@ApiOperation(value="keko-编辑", notes="keko-编辑")
	@PutMapping(value = "/edit")
	public Result<?> edit(@RequestBody Keko keko) {
		kekoService.updateById(keko);
		return Result.OK("编辑成功!");
	}

	/**
	 *   通过id删除
	 *
	 * @param id
	 * @return
	 */
	@AutoLog(value = "keko-通过id删除")
	@ApiOperation(value="keko-通过id删除", notes="keko-通过id删除")
	@DeleteMapping(value = "/delete")
	public Result<?> delete(@RequestParam(name="id",required=true) String id) {
		kekoService.removeById(id);
		return Result.OK("删除成功!");
	}

	/**
	 *  批量删除
	 *
	 * @param ids
	 * @return
	 */
	@AutoLog(value = "keko-批量删除")
	@ApiOperation(value="keko-批量删除", notes="keko-批量删除")
	@DeleteMapping(value = "/deleteBatch")
	public Result<?> deleteBatch(@RequestParam(name="ids",required=true) String ids) {
		this.kekoService.removeByIds(Arrays.asList(ids.split(",")));
		return Result.OK("批量删除成功!");
	}

	/**
	 * 通过id查询
	 *
	 * @param id
	 * @return
	 */
	@AutoLog(value = "keko-通过id查询")
	@ApiOperation(value="keko-通过id查询", notes="keko-通过id查询")
	@GetMapping(value = "/queryById")
	public Result<?> queryById(@RequestParam(name="id",required=true) String id) {
		Keko keko = kekoService.getById(id);
		if(keko==null) {
			return Result.error("未找到对应数据");
		}
		return Result.OK(keko);
	}

    /**
    * 导出excel
    *
    * @param request
    * @param keko
    */
    @RequestMapping(value = "/exportXls")
    public ModelAndView exportXls(HttpServletRequest request, Keko keko) {
        return super.exportXls(request, keko, Keko.class, "keko");
    }

    /**
      * 通过excel导入数据
    *
    * @param request
    * @param response
    * @return
    */
    @RequestMapping(value = "/importExcel", method = RequestMethod.POST)
    public Result<?> importExcel(HttpServletRequest request, HttpServletResponse response) {
        return super.importExcel(request, response, Keko.class);
    }


	 /**
	  * 同步Itkeko
	  */
	 @GetMapping(value = "/getItkeko/{budat}")
	 public Result<?> getItkeko(@PathVariable("budat") String budat) {
		 String res = "操作成功";
		 try {

			 Map<String,List<wmientity>> map = SAPGetDocUtils.getItkeko(budat);
			 List<wmientity> materiallist = map.get("IT_KEKO");
			 for (wmientity wmientity : materiallist) {
				 try {
					 Keko keko = new Keko();
					 keko.setKalnr(wmientity.getQuery01());
					 keko.setKadky(wmientity.getQuery02());
					 keko.setMatnr(wmientity.getQuery03());
					 keko.setFactory(wmientity.getQuery04());
					 keko.setBwkey(wmientity.getQuery05());
					 keko.setBwtar(wmientity.getQuery06());
					 keko.setKokrs(wmientity.getQuery07());
					 keko.setKadat(wmientity.getQuery08());
					 keko.setBidat(wmientity.getQuery09());
					 List<Keko> keko1 = kekoService.lambdaQuery()
							 .eq(Keko::getKalnr,keko.getKalnr())
							 .list();
					 for (Keko keko2 : keko1) {
						 kekoService.removeById(keko2.getId());
					 }
					 List<Ckis> ckis1 = ckisService.lambdaQuery()
							 .eq(Ckis::getKalnr,keko.getKalnr())
							 .list();
					 for (Ckis ckis2 : ckis1) {
						 ckisService.removeById(ckis2.getId());
					 }
					 kekoService.save(keko);
				 } catch (Exception e) {
				 }
			 }


			 List<wmientity> materiallist2 = map.get("IT_MAKT");
			 for (wmientity wmientity : materiallist2) {
				 try {
					 Makt makt = new Makt();
					 makt.setMatnr(wmientity.getQuery01());
					 makt.setSpras(wmientity.getQuery02());
					 makt.setMaktx(wmientity.getQuery03());
					 makt.setMaktg(wmientity.getQuery04());
					 List<Makt> makt1 = maktService.lambdaQuery()
							 .eq(Makt::getMatnr,makt.getMatnr())
							 .list();
					 for (Makt makt2 : makt1) {
						 maktService.removeById(makt2.getId());
					 }
					 maktService.save(makt);
				 } catch (Exception e) {
				 }
			 }
			 List<wmientity> materiallist3 = map.get("IT_CSKU");
			 for (wmientity wmientity : materiallist3) {
				 try {
					 Csku csku = new Csku();
					 csku.setKtopl(wmientity.getQuery01());
					 csku.setKstar(wmientity.getQuery02());
					 csku.setKtext(wmientity.getQuery03());
					 csku.setLtext(wmientity.getQuery04());
					 List<Csku> csku1 = cskuService.lambdaQuery()
							 .eq(Csku::getKtopl,csku.getKtopl())
							 .eq(Csku::getKstar,csku.getKstar())
							 .list();
					 for (Csku csku2 : csku1) {
						 cskuService.removeById(csku2.getId());
					 }
					 cskuService.save(csku);
				 } catch (Exception e) {
				 }
			 }

			 List<wmientity> materiallist4 = map.get("IT_CKIS");
			 for (wmientity wmientity : materiallist4) {
				 try {
					 Ckis ckis = new Ckis();
					 ckis.setKalnr(wmientity.getQuery01());
					 ckis.setKstar(wmientity.getQuery02());
					 ckis.setBukrs(wmientity.getQuery03());
					 ckis.setFactory(wmientity.getQuery04());
					 ckis.setMatnr(wmientity.getQuery05());
					 ckis.setGpreis(wmientity.getQuery06());
					 ckis.setFwaer(wmientity.getQuery07());
					 ckis.setMenge(wmientity.getQuery08());
					 ckis.setMeeht(wmientity.getQuery09());

					 ckisService.save(ckis);
				 } catch (Exception e) {
				 }
			 }

			 return Result.ok(res);
		 } catch (Exception e) {
			 res = "操作失败";
			 return Result.error(res);
		 }

	 }

}
