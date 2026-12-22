package cn.iocoder.yudao.module.ome.framework.web.config;

import cn.iocoder.yudao.framework.swagger.config.YudaoSwaggerAutoConfiguration;
import org.springdoc.core.models.GroupedOpenApi;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

/**
 * ome 模块的 web 组件 Configuration
 */
@Configuration(proxyBeanMethods = false)
public class OmeWebConfiguration {

    @Bean
    public GroupedOpenApi omeGroupedOpenApi() {
        return YudaoSwaggerAutoConfiguration.buildGroupedOpenApi("ome");
    }

}
