package cn.iocoder.yudao.module.member.service.address;

import cn.hutool.core.collection.CollUtil;
import cn.hutool.core.util.ObjUtil;
import cn.hutool.core.util.StrUtil;
import cn.iocoder.yudao.framework.ip.core.Area;
import cn.iocoder.yudao.framework.ip.core.utils.AreaUtils;
import cn.iocoder.yudao.module.member.controller.app.address.vo.AppAddressSaveReqVO;
import cn.iocoder.yudao.module.member.convert.address.AddressConvert;
import cn.iocoder.yudao.module.member.dal.dataobject.address.MemberAddressDO;
import cn.iocoder.yudao.module.member.dal.mysql.address.MemberAddressMapper;
import com.google.common.annotations.VisibleForTesting;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.validation.annotation.Validated;

import jakarta.annotation.Resource;
import java.util.ArrayList;
import java.util.List;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

import static cn.iocoder.yudao.framework.common.exception.util.ServiceExceptionUtil.exception;
import static cn.iocoder.yudao.module.member.enums.ErrorCodeConstants.ADDRESS_NOT_EXISTS;

/**
 * 用户收件地址 Service 实现类
 *
 * @author 芋道源码
 */
@Service
@Validated
public class AddressServiceImpl implements AddressService {

    /**
     * 省 / 市 / 区三级行政区划拆分正则
     */
    private static final Pattern REGION_PATTERN = Pattern.compile(
            "^(.*?(?:省|自治区|特别行政区))?(.*?(?:市|自治州|地区|盟))?(.*?(?:区|县|旗))?(.*)$");

    @Resource
    private MemberAddressMapper memberAddressMapper;

    @Override
    @Transactional(rollbackFor = Exception.class)
    public Long createAddress(Long userId, AppAddressSaveReqVO createReqVO) {
        // 如果添加的是默认收件地址，则将原默认地址修改为非默认
        if (Boolean.TRUE.equals(createReqVO.getDefaultStatus())) {
            List<MemberAddressDO> addresses = memberAddressMapper.selectListByUserIdAndDefaultStatus(userId, true);
            addresses.forEach(address -> memberAddressMapper.updateById(new MemberAddressDO().setId(address.getId()).setDefaultStatus(false)));
        }

        // 插入（创建时不接受指定编号）
        MemberAddressDO address = AddressConvert.INSTANCE.convert(createReqVO).setId(null).setUserId(userId);
        address.setAreaId(resolveAreaId(createReqVO));
        memberAddressMapper.insert(address);
        // 返回
        return address.getId();
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void updateAddress(Long userId, AppAddressSaveReqVO updateReqVO) {
        // 校验存在，校验是否能够操作
        validateAddressExists(userId, updateReqVO.getId());

        // 如果修改的是默认收件地址，则将原默认地址修改为非默认
        if (Boolean.TRUE.equals(updateReqVO.getDefaultStatus())) {
            List<MemberAddressDO> addresses = memberAddressMapper.selectListByUserIdAndDefaultStatus(userId, true);
            addresses.stream().filter(u -> ObjUtil.notEqual(u.getId(), updateReqVO.getId())) // 排除自己
                    .forEach(address -> memberAddressMapper.updateById(new MemberAddressDO().setId(address.getId()).setDefaultStatus(false)));
        }

        // 更新
        MemberAddressDO updateObj = AddressConvert.INSTANCE.convert(updateReqVO);
        updateObj.setAreaId(resolveAreaId(updateReqVO));
        memberAddressMapper.updateById(updateObj);
    }

    @Override
    public void deleteAddress(Long userId, Long id) {
        // 校验存在，校验是否能够操作
        validateAddressExists(userId, id);
        // 删除
        memberAddressMapper.deleteById(id);
    }

    /**
     * 校验收件地址存在，并且属于该用户
     */
    @VisibleForTesting
    void validateAddressExists(Long userId, Long id) {
        MemberAddressDO addressDO = getAddress(userId, id);
        if (addressDO == null) {
            throw exception(ADDRESS_NOT_EXISTS);
        }
    }

    @Override
    public MemberAddressDO getAddress(Long userId, Long id) {
        return memberAddressMapper.selectByIdAndUserId(id, userId);
    }

    @Override
    public List<MemberAddressDO> getAddressList(Long userId) {
        return memberAddressMapper.selectListByUserIdAndDefaultStatus(userId, null);
    }

    @Override
    public MemberAddressDO getDefaultUserAddress(Long userId) {
        List<MemberAddressDO> addresses = memberAddressMapper.selectListByUserIdAndDefaultStatus(userId, true);
        return CollUtil.getFirst(addresses);
    }

    /**
     * 根据小程序地图选点回传的省市区文本解析地区编号，解析失败时回退到请求传入的 areaId
     */
    private Long resolveAreaId(AppAddressSaveReqVO reqVO) {
        Area area = parseRegionArea(reqVO.getRegion());
        return area != null ? area.getId().longValue() : reqVO.getAreaId();
    }

    private Area parseRegionArea(String region) {
        String text = StrUtil.trimToEmpty(region).replaceAll("\\s+", "");
        if (StrUtil.isEmpty(text)) {
            return null;
        }
        Matcher matcher = REGION_PATTERN.matcher(text);
        if (!matcher.matches()) {
            return null;
        }
        String province = StrUtil.trimToEmpty(matcher.group(1));
        String city = StrUtil.trimToEmpty(matcher.group(2));
        String district = StrUtil.trimToEmpty(matcher.group(3));
        // 直辖市地址通常不重复省份，例如「北京市朝阳区」需要补齐为「北京市/北京市/朝阳区」
        if (StrUtil.isEmpty(province) && StrUtil.isNotEmpty(city)) {
            province = city;
        }
        List<String> paths = new ArrayList<>();
        if (StrUtil.isNotEmpty(province)) {
            paths.add(province);
        }
        if (StrUtil.isNotEmpty(city)) {
            paths.add(city);
        }
        if (StrUtil.isNotEmpty(district)) {
            paths.add(district);
        }
        Area current = AreaUtils.getArea(Area.ID_CHINA);
        for (String path : paths) {
            current = findChildArea(current, path);
            if (current == null) {
                return null;
            }
        }
        return current;
    }

    private Area findChildArea(Area parent, String name) {
        if (parent == null || parent.getChildren() == null) {
            return null;
        }
        for (Area child : parent.getChildren()) {
            if (name.equals(child.getName())) {
                return child;
            }
        }
        return null;
    }

}
