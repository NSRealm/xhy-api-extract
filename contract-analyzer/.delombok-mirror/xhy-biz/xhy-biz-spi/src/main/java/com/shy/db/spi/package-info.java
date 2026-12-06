/**
 * 协会易持久化子域之间的 SPI（Service Provider Interface）契约层。
 * <p><b>职责</b>：只放跨域调用的接口与必要的入参/出参类型，不放实现、不放 Spring 配置、不放 Mapper。</p>
 * <p><b>依赖规则</b>：本模块不得依赖任何 {@code xhy-db-*}、{@code xhy-db} 实现模块；避免循环依赖。若契约需要共享枚举/DTO，优先复用 {@code xhy-common}，再考虑极小体积的 SPI 内 DTO。</p>
 * <p><b>实现与装配</b>：由对应域模块（如 {@code xhy-db-member}）提供 {@code @Service} 实现；调用方（其它 {@code xhy-db-*} 或 {@code xhy-db}）仅依赖本包中的接口类型，由 Spring 按类型注入。</p>
 */
package com.shy.db.spi;
