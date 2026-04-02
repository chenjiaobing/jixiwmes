package com.base.boot.basecloud.wms.basic.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.base.common.constant.DataBaseConstant;
import com.base.common.util.CommonUtils;
import com.base.boot.basecloud.wms.basic.entity.BaseBom;
import com.base.boot.basecloud.wms.basic.entity.BaseBomChildren;
import com.base.boot.basecloud.wms.basic.mapper.BaseBomChildrenMapper;
import com.base.boot.basecloud.wms.basic.mapper.BaseBomMapper;
import com.base.boot.basecloud.wms.basic.service.IBaseBomService;
import com.base.modules.wms.busi.webapi.entity.BusiStockWv;
import com.base.modules.wms.busi.webapi.service.IBusiStockWvService;
import org.apache.commons.lang.StringUtils;
import org.springframework.stereotype.Service;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.transaction.annotation.Transactional;
import java.io.Serializable;
import java.math.BigDecimal;
import java.math.RoundingMode;
import java.util.*;

import static com.base.common.constant.CommonConstant.BASE_STORETYPE_JIPEI;

/**
 * @Description: BOM母件管理
 * @Author: base-boot
 * @Date:   2022-03-13
 * @Version: V1.0
 */
@Service
public class BaseBomServiceImpl extends ServiceImpl<BaseBomMapper, BaseBom> implements IBaseBomService {

	@Autowired
	private BaseBomMapper baseBomMapper;
	@Autowired
	private BaseBomChildrenMapper baseBomChildrenMapper;
	@Autowired
	private IBusiStockWvService stockWvService;

	@Override
	@Transactional
	public void saveMain(BaseBom baseBom, List<BaseBomChildren> baseBomChildrenList) {
		baseBomMapper.insert(baseBom);
		if(baseBomChildrenList!=null && baseBomChildrenList.size()>0) {
			for(BaseBomChildren entity:baseBomChildrenList) {
				//外键设置
				entity.setSeq(baseBom.getSeq());
				baseBomChildrenMapper.insert(entity);
			}
		}
	}

	@Override
	@Transactional
	public void updateMain(BaseBom baseBom,List<BaseBomChildren> baseBomChildrenList) {
		baseBomMapper.updateById(baseBom);
 		//1.先删除子表数据
		if (CommonUtils.getDatabaseTypeEnum().getDb().equalsIgnoreCase(DataBaseConstant.DB_TYPE_ORACLE)){
			baseBomChildrenMapper.deleteByMainIdOracle(baseBom.getId());
		}else {
			baseBomChildrenMapper.deleteByMainId(baseBom.getId());
		}

		//2.子表数据重新插入
		if(baseBomChildrenList!=null && baseBomChildrenList.size()>0) {
			for(BaseBomChildren entity:baseBomChildrenList) {
				//外键设置
				entity.setSeq(baseBom.getSeq());
				entity.setMotherNo1(baseBom.getMotherNo1());

				baseBomChildrenMapper.insert(entity);
			}
		}
	}

	@Override
	@Transactional
	public void delMain(String id) {
		BaseBom baseBom = baseBomMapper.selectById(id);
		if (CommonUtils.getDatabaseTypeEnum().getDb().equalsIgnoreCase(DataBaseConstant.DB_TYPE_ORACLE)){
			baseBomChildrenMapper.deleteByMainIdOracle(baseBom.getSeq());
		}else {
			baseBomChildrenMapper.deleteByMainId(baseBom.getSeq());
		}
		baseBomMapper.deleteById(id);
	}

	@Override
	@Transactional
	public void delBatchMain(Collection<? extends Serializable> idList) {
		for(Serializable id:idList) {
			BaseBom baseBom = baseBomMapper.selectById(id);
			if (CommonUtils.getDatabaseTypeEnum().getDb().equalsIgnoreCase(DataBaseConstant.DB_TYPE_ORACLE)){
				baseBomChildrenMapper.deleteByMainIdOracle(baseBom.getSeq());
			}else {
				baseBomChildrenMapper.deleteByMainId(baseBom.getSeq());
			}
			baseBomMapper.deleteById(id);
		}
	}

	@Override
	public BaseBom getByMotherNo1(String markNo) {
		LambdaQueryWrapper<BaseBom> qwBom = new LambdaQueryWrapper<>();
		qwBom.eq(BaseBom::getMotherNo1,markNo);
		return this.getOne(qwBom,false);
	}
	@Override
	public BaseBom getBySeq(String seq) {
		LambdaQueryWrapper<BaseBom> qwBom = new LambdaQueryWrapper<>();
		qwBom.eq(BaseBom::getSeq,seq);
		return this.getOne(qwBom,false);
	}

	@Override
	public List<Map<String, String>> getQttj() {
		return getBomQttj("");
	}

	public List<Map<String, String>> getBomQttj(String vsn){

		QueryWrapper<BaseBom> qwBom = new QueryWrapper<>();
		qwBom.select(" DISTINCT mother_no1 ");
		qwBom.eq("assembly_type","VSNbom");
		if (StringUtils.isNotBlank(vsn)){
			qwBom.eq("mother_no1",vsn);
		}
		List<BaseBom> boms = baseBomMapper.selectList(qwBom);

		List<Map<String,String>> list = new ArrayList<>();

		for (BaseBom bom : boms) {
			// 库内齐套 开始
			List<String> storeTypeNos = new ArrayList<>();
			storeTypeNos.add("200");
			storeTypeNos.add("300");
			storeTypeNos.add("400");
			storeTypeNos.add("500");
			storeTypeNos.add("510");
			storeTypeNos.add("520");
			storeTypeNos.add("900");
			// 计算齐套数量
			TreeMap<BigDecimal, BigDecimal> vsnTreeMap = getVsnTreeMap(storeTypeNos, bom.getMotherNo1());
			// 取出最小的key 就是齐套的最大数量
			BigDecimal firstKey = vsnTreeMap.firstKey();
			if (firstKey.compareTo(BigDecimal.ZERO) > 0) {
				Map<String,String> map = new HashMap<>();
				map.put("VSN",bom.getMotherNo1());
				map.put("area","翻包区");
				map.put("com_sets",firstKey.intValue()+"");
				list.add(map);
			}
			// 库内齐套 结束

			// 翻包区齐套 开始
			List<String> storeTypeNos1 = new ArrayList<>();
			storeTypeNos.add("600");
			// 计算齐套数量
			TreeMap<BigDecimal, BigDecimal> vsnTreeMap1 = getVsnTreeMap(storeTypeNos1, bom.getMotherNo1());
			// 取出最小的key 就是齐套的最大数量
			BigDecimal firstKey1 = vsnTreeMap1.firstKey();
			if (firstKey1.compareTo(BigDecimal.ZERO) > 0) {
				Map<String,String> map = new HashMap<>();
				map.put("VSN",bom.getMotherNo1());
				map.put("area","翻包区");
				map.put("com_sets",firstKey1.intValue()+"");
				list.add(map);
			}
			// 翻包区齐套 结束

			// 集配区齐套 开始
			List<String> storeTypeNos2 = new ArrayList<>();
			storeTypeNos.add(BASE_STORETYPE_JIPEI);
			// 计算齐套数量
			TreeMap<BigDecimal, BigDecimal> vsnTreeMap2 = getVsnTreeMap(storeTypeNos2, bom.getMotherNo1());
			// 取出最小的key 就是齐套的最大数量
			BigDecimal firstKey2 = vsnTreeMap2.firstKey();
			if (firstKey2.compareTo(BigDecimal.ZERO) > 0) {
				Map<String,String> map = new HashMap<>();
				map.put("VSN",bom.getMotherNo1());
				map.put("area","翻包区");
				map.put("com_sets",firstKey2.intValue()+"");
				list.add(map);
			}
			// 集配区齐套 结束

		}


		return list;
	}

	public TreeMap<BigDecimal,BigDecimal> getVsnTreeMap(List<String> storeTypeNos,String vsn){

		// 查到库内所有库存
		List<BusiStockWv> stockWvs = stockWvService.getStockLpByStorTypeNo(storeTypeNos);
		Map<String, BigDecimal> stockMap = new HashMap<>();
		for (BusiStockWv stockWv : stockWvs) {
			// 转map方便计算
			stockMap.put(stockWv.getMaterialCode(),stockWv.getStockNum());
		}

		BaseBom boms1 = baseBomMapper.getOneBomByVsn(vsn);
		String seq = boms1.getSeq();
		List<BaseBomChildren> chs = baseBomChildrenMapper.selectByMainId(seq);

		// vsn每个bom可以生产的数量
		TreeMap<BigDecimal,BigDecimal> vsnNum = new TreeMap<>();
		outer: for (BaseBomChildren ch : chs) {
			// 循环计算齐套数量
			BigDecimal sonNum = new BigDecimal(ch.getBomNum());
			String sonNo1 = ch.getSonNo1();

			// 判断当前子件是否为总成件
			LambdaQueryWrapper<BaseBom> qwBom1 = new LambdaQueryWrapper<>();
			qwBom1.eq(BaseBom::getMotherNo1,sonNo1);
			qwBom1.eq(BaseBom::getAssemblyType,"总成bom");
			BaseBom sonBom = this.getOne(qwBom1, false);

			if (sonBom != null) {
				List<BaseBomChildren> sonShildren = baseBomChildrenMapper.selectByMainId(sonBom.getSeq());

				TreeMap<BigDecimal,BigDecimal> treeMap = new TreeMap<>();
				for (BaseBomChildren children : sonShildren) {
					// 一辆车需要用到的数量
					BigDecimal big = new BigDecimal(children.getBomNum()).multiply(sonNum);

					// 获取物料数量
					BigDecimal decimal = stockMap.get(children.getSonNo1());
					// 向下取整，算出能产几个
					BigDecimal maxNum = decimal.divide(big,0, RoundingMode.DOWN);

					// 判断是否有总成物料物料数量
					BigDecimal decimal1 = stockMap.get(ch.getSonNo1());
					// 向下取整，算出能产几个
					BigDecimal maxNum1 = decimal1.divide(sonNum,0, RoundingMode.DOWN);
					// 加上子件齐套
					maxNum = maxNum.add(maxNum1);

					treeMap.put(maxNum,maxNum);
					if (maxNum.compareTo(BigDecimal.ZERO) <= 0) {
						vsnNum.put(maxNum,maxNum);
						break outer;
					}
				}
				// 获取最少的添加到vsnMap中
				Map.Entry<BigDecimal, BigDecimal> entry = treeMap.firstEntry();
				BigDecimal key = entry.getKey();
				vsnNum.put(key,key);

			}else{
				// 获取物料数量
				BigDecimal decimal = stockMap.get(ch.getSonNo1());
				BigDecimal big = new BigDecimal(ch.getBomNum());
				if (decimal == null) {
					decimal = BigDecimal.ZERO;
				}
				// 向下取整，算出能产几个
				BigDecimal maxNum = decimal.divide(big,0, RoundingMode.DOWN);
				vsnNum.put(maxNum,maxNum);
				if (maxNum.compareTo(BigDecimal.ZERO) <= 0) {
					break;
				}
			}

		}
		return vsnNum;
	}

}
