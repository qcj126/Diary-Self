package diary.xxljob.executor.config;

import com.xxl.job.core.executor.impl.XxlJobSpringExecutor;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
public class XxlJobConfig {

    @Bean
    public XxlJobSpringExecutor xxlJobExecutor(
            @Value("${xxl.job.admin.addresses}") String adminAddresses,
            @Value("${xxl.job.admin.accessToken:}") String accessToken,
            @Value("${xxl.job.admin.timeout:3}") int timeout,
            @Value("${xxl.job.executor.enabled:true}") boolean enabled,
            @Value("${xxl.job.executor.appname}") String appname,
            @Value("${xxl.job.executor.address:}") String address,
            @Value("${xxl.job.executor.ip:}") String ip,
            @Value("${xxl.job.executor.port:9999}") int port,
            @Value("${xxl.job.executor.logpath:./logs/xxl-job}") String logPath,
            @Value("${xxl.job.executor.logretentiondays:30}") int logRetentionDays,
            @Value("${xxl.job.executor.excludedpackage:}") String excludedPackage) {
        XxlJobSpringExecutor executor = new XxlJobSpringExecutor();
        executor.setAdminAddresses(adminAddresses);
        executor.setAccessToken(accessToken);
        executor.setTimeout(timeout);
        executor.setEnabled(enabled);
        executor.setAppname(appname);
        executor.setAddress(address);
        executor.setIp(ip);
        executor.setPort(port);
        executor.setLogPath(logPath);
        executor.setLogRetentionDays(logRetentionDays);
        executor.setExcludedPackage(excludedPackage);
        return executor;
    }
}
