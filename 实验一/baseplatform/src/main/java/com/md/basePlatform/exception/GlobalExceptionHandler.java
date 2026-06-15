package com.md.basePlatform.exception;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.web.bind.annotation.ControllerAdvice;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

/**
 * 页面控制器的全局异常处理。
 */
@ControllerAdvice(basePackages = "com.md.basePlatform.controller")
public class GlobalExceptionHandler {

    private static final Logger log = LoggerFactory.getLogger(GlobalExceptionHandler.class);

    /**
     * 非法参数（例如记录不存在）时回到列表并提示。
     *
     * @param ex                 异常
     * @param redirectAttributes flash
     * @return 重定向路径
     */
    @ExceptionHandler(IllegalArgumentException.class)
    public String handleIllegalArgument(IllegalArgumentException ex,
                                        RedirectAttributes redirectAttributes) {
        log.warn("Bad request: {}", ex.getMessage());
        redirectAttributes.addFlashAttribute("error", ex.getMessage());
        return "redirect:/drones";
    }
}
