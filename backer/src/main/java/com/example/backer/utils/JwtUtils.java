package com.example.backer.utils;

import com.auth0.jwt.JWT;
import com.auth0.jwt.JWTVerifier;
import com.auth0.jwt.algorithms.Algorithm;
import com.auth0.jwt.exceptions.JWTVerificationException;
import com.auth0.jwt.interfaces.Claim;
import com.auth0.jwt.interfaces.DecodedJWT;
import jakarta.annotation.Resource;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.data.redis.core.StringRedisTemplate;
import org.springframework.security.core.GrantedAuthority;
import org.springframework.security.core.userdetails.User;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.stereotype.Component;

import java.util.Calendar;
import java.util.Date;
import java.util.Map;
import java.util.UUID;
import java.util.concurrent.TimeUnit;
/**
 * JWT令牌工具类
 *
 * 该工具类用于处理JWT令牌的生成、验证、解析和失效管理功能。
 * 基于Auth0 JWT库实现令牌的完整生命周期管理，支持HMAC256算法加密。
 * 集成Redis黑名单机制，实现令牌的主动失效和安全控制。
 * 提供令牌与Spring Security UserDetails的双向转换功能。
 * 支持分布式环境下的令牌状态同步和一致性保证。
 * 主要用于用户认证、授权验证和安全会话管理等场景。
 *
 * @author tyuou2
 * @version 1.0
 * @since 2025
 */
@Component
public class JwtUtils {

    @Value("${spring.security.jwt.key}")  // 修正为实际路径
    String key;
    @Value("${spring.security.jwt.expire}")  // 修正为实际路径
    int expire;

    @Resource
    StringRedisTemplate template;
    /**
     * 使JWT令牌失效
     *
     * 将指定的JWT令牌加入Redis黑名单，使其立即失效。
     * 从Authorization头部提取令牌，验证其有效性后加入黑名单。
     * 计算剩余有效时间，确保黑名单记录在令牌自然过期后自动清理。
     * 用于用户登出、强制下线和安全事件响应等场景。
     *
     * @param headerToken 完整的Authorization头部值，格式为"Bearer token"
     * @return 如果成功失效返回true，如果令牌无效或已在黑名单中返回false
     */
    public boolean invalidateJwt(String headerToken){
        String token = this.convertToken(headerToken);
        if(token==null){
            return false;
        }
        Algorithm algorithm = Algorithm.HMAC256(key);
        JWTVerifier jwtVerifier = JWT.require(algorithm).build();
        try{
            DecodedJWT jwt= jwtVerifier.verify(token);
            String id= jwt.getId();
            return deleteToken(id,jwt.getExpiresAt());
        }
        catch (JWTVerificationException e){
            return false;
        }
    }

    /**
     * 将令牌ID加入黑名单
     *
     * 将JWT的唯一ID加入Redis黑名单，设置过期时间与令牌剩余有效期一致。
     * 检查令牌是否已在黑名单中，避免重复操作。
     * 计算令牌剩余有效时间，确保黑名单记录的合理生命周期。
     *
     * @param uuid JWT令牌的唯一标识符
     * @param time JWT令牌的过期时间
     * @return 如果成功加入黑名单返回true，如果已存在返回false
     */
    private  boolean deleteToken(String uuid,Date time){
        if(this.isInvalidToken(uuid)){
            return false;
        }
        Date now = new Date();
        long expire= Math.max(time.getTime()-now.getTime(),0);
        template.opsForValue().set(Const.JWT_BLACK_LIST+uuid,"",expire, TimeUnit.MILLISECONDS);

        return true;
    }

    /**
     * 检查令牌是否在黑名单中
     *
     * 根据JWT的唯一ID检查其是否已被加入Redis黑名单。
     * 用于快速判断令牌的有效状态，防止已失效令牌的使用。
     *
     * @param uuid JWT令牌的唯一标识符
     * @return 如果令牌在黑名单中返回true，否则返回false
     */
    private boolean isInvalidToken(String uuid){
        return template.hasKey(Const.JWT_BLACK_LIST+uuid);
    }

    /**
     * 解析并验证JWT令牌
     *
     * 从Authorization头部提取JWT令牌，验证签名和有效期。
     * 检查令牌是否在黑名单中，确保已失效令牌无法通过验证。
     * 验证令牌的过期时间，防止过期令牌的使用。
     * 返回解析后的JWT对象，包含用户信息和权限数据。
     *
     * @param headerToken 完整的Authorization头部值，格式为"Bearer token"
     * @return 如果验证成功返回DecodedJWT对象，如果验证失败返回null
     */
    public DecodedJWT resolveJwt(String headerToken){
        String token = this.convertToken(headerToken);
        if(token==null){
            return null;
        }
        Algorithm algorithm = Algorithm.HMAC256(key);
        JWTVerifier jwtVerifier = JWT.require(algorithm).build();

        try{
            DecodedJWT verify = jwtVerifier.verify(token);
            if(this.isInvalidToken(verify.getId())){
                return null;
            }
            Date expiresAt= verify.getExpiresAt();
            return new Date().after(expiresAt)?null:verify;
        }
        catch (JWTVerificationException e){
            return null;
        }
    }

    /**
     * 创建JWT令牌
     *
     * 根据用户详情信息生成新的JWT令牌，包含用户ID、用户名和权限信息。
     * 使用UUID生成唯一的令牌ID，便于后续的黑名单管理。
     * 设置令牌的签发时间和过期时间，确保令牌的时效性。
     * 将用户权限列表编码到令牌中，支持细粒度的权限控制。
     *
     * @param details Spring Security用户详情对象，包含用户名和权限信息
     * @param id 用户的唯一标识符
     * @param username 用户名
     * @return 生成的JWT令牌字符串
     */
    public String createJwt(UserDetails details, Integer id, String username){
        Algorithm algorithm = Algorithm.HMAC256(key);
        Date expire = this.expireTime();
        return JWT.create()
                .withJWTId(UUID.randomUUID().toString())
                .withClaim("id",id)
                .withClaim("name",username)
                .withClaim("authorities",details.getAuthorities().stream().map(GrantedAuthority::getAuthority).toList())
                .withExpiresAt(expire)
                .withIssuedAt(new Date())
                .sign(algorithm);
    }

    /**
     * 计算JWT令牌过期时间
     *
     * 根据配置的过期天数计算令牌的具体过期时间戳。
     * 使用Calendar类进行日期计算，确保时间计算的准确性。
     * 过期时间 = 当前时间 + 配置天数 * 24小时。
     *
     * @return JWT令牌的过期时间Date对象
     */
    public Date expireTime(){
        Calendar calendar = Calendar.getInstance();
        calendar.add(Calendar.HOUR, expire*24);
        return calendar.getTime();
    }
    /**
     * 将JWT令牌转换为Spring Security UserDetails对象
     *
     * 从解析的JWT令牌中提取用户信息，构建UserDetails对象。
     * 提取用户名、权限列表等信息，设置占位符密码。
     * 用于Spring Security上下文的用户信息设置。
     *
     * @param jwt 已解析的JWT令牌对象
     * @return 构建的UserDetails对象，包含用户名和权限信息
     */
    public UserDetails toUser(DecodedJWT jwt){
       Map<String, Claim> claims= jwt.getClaims();
       return User.withUsername(claims.get("name").asString())
               .password("******")
               .authorities(claims.get("authorities").asArray(String.class))
               .build();
    }

    /**
     * 从JWT令牌中提取用户ID
     *
     * 从JWT的声明中解析出用户的唯一标识符。
     * 用于后续业务逻辑中的用户身份识别和数据关联。
     *
     * @param jwt 已解析的JWT令牌对象
     * @return 用户的唯一标识符
     */
    public Integer toId(DecodedJWT jwt){
        Map<String, Claim> claims= jwt.getClaims();
        return claims.get("id").asInt();
    }

    /**
     * 从Authorization头部提取JWT令牌
     *
     * 验证Authorization头部格式，提取Bearer后的令牌部分。
     * 检查头部是否以"Bearer "开头，确保格式的正确性。
     * 去除"Bearer "前缀，返回纯净的JWT令牌字符串。
     *
     * @param headerToken 完整的Authorization头部值
     * @return 提取的JWT令牌字符串，格式错误时返回null
     */
    private String convertToken(String headerToken){
        if(headerToken==null||!headerToken.startsWith("Bearer ")){
            return null;
        }
        return headerToken.substring(7);
    }
}
