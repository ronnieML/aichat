package com.hes.aichat.enums;

/**
* AI提供商枚举
* 定义支持的AI服务提供商
*/
public enum AIProvider {
   /**
    * Google Gemini
    */
   GEMINI("gemini", "Google Gemini"),
   
   /**
    * OpenAI GPT
    */
   OPENAI("openai", "OpenAI GPT"),
   
   /**
    * Anthropic Claude
    */
   CLAUDE("claude", "Anthropic Claude"),
   
   /**
    * 阿里云通义千问
    */
   QWEN("qwen", "阿里云通义千问"),
   
   /**
    * 百度文心一言
    */
   ERNIE("ernie", "百度文心一言"),
   
   /**
    * 智谱GLM
    */
   GLM("glm", "智谱GLM"),
   
   /**
    * 讯飞星火
    */
   SPARK("spark", "讯飞星火");
   
   private final String value;
   private final String displayName;
   
   AIProvider(String value, String displayName) {
       this.value = value;
       this.displayName = displayName;
   }
   
   public String getValue() {
       return value;
   }
   
   public String getDisplayName() {
       return displayName;
   }
   
   @Override
   public String toString() {
       return displayName;
   }
   
   /**
    * 根据字符串值获取对应的枚举
    */
   public static AIProvider fromValue(String value) {
       for (AIProvider provider : AIProvider.values()) {
           if (provider.value.equalsIgnoreCase(value)) {
               return provider;
           }
       }
       throw new IllegalArgumentException("未知的AI提供商: " + value);
   }
   
   /**
    * 检查是否为国产AI
    */
   public boolean isDomestic() {
       return this == QWEN || this == ERNIE || this == GLM || this == SPARK;
   }
   
   /**
    * 检查是否为国外AI
    */
   public boolean isForeign() {
       return !isDomestic();
   }
}