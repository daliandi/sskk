package com.md.basePlatform.controller;

import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.md.basePlatform.domain.Drone;
import com.md.basePlatform.service.DroneService;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import javax.validation.Valid;
import java.util.List;

/**
 * 无人机页面控制器。
 */
@Controller
@RequestMapping("/drones")
public class DroneController {

    private final DroneService droneService;
    private final ObjectMapper objectMapper;

    public DroneController(DroneService droneService, ObjectMapper objectMapper) {
        this.droneService = droneService;
        this.objectMapper = objectMapper;
    }

    /**
     * 列表页。
     *
     * @param model model
     * @return 视图名
     */
    @GetMapping
    public String list(Model model) throws JsonProcessingException {
        List<Drone> drones = droneService.list();
        model.addAttribute("drones", drones);
        model.addAttribute("dronesJson", objectMapper.writeValueAsString(drones));
        return "drones/list";
    }

    /**
     * 新建表单。
     *
     * @param model model
     * @return 视图名
     */
    @GetMapping("/new")
    public String createForm(Model model) {
        model.addAttribute("drone", new Drone());
        model.addAttribute("formTitle", "新增无人机");
        return "drones/form";
    }

    /**
     * 新建提交。
     *
     * @param drone            表单
     * @param bindingResult    校验结果
     * @param redirectAttributes flash
     * @return 重定向或表单页
     */
    @PostMapping
    public String create(@Valid @ModelAttribute("drone") Drone drone,
                         BindingResult bindingResult,
                         Model model,
                         RedirectAttributes redirectAttributes) {
        if (bindingResult.hasErrors()) {
            model.addAttribute("formTitle", "新增无人机");
            return "drones/form";
        }
        droneService.create(drone);
        redirectAttributes.addFlashAttribute("msg", "已保存，AI 已生成规格属性");
        return "redirect:/drones";
    }

    /**
     * 编辑表单。
     *
     * @param id    主键
     * @param model model
     * @return 视图名
     */
    @GetMapping("/{id}/edit")
    public String editForm(@PathVariable("id") Long id, Model model) {
        Drone drone = droneService.get(id)
                .orElseThrow(() -> new IllegalArgumentException("无人机不存在: " + id));
        model.addAttribute("drone", drone);
        model.addAttribute("formTitle", "编辑无人机");
        return "drones/form";
    }

    /**
     * 更新提交。
     *
     * @param drone            表单
     * @param bindingResult    校验
     * @param redirectAttributes flash
     * @return 重定向或表单页
     */
    @PostMapping("/update")
    public String update(@Valid @ModelAttribute("drone") Drone drone,
                         BindingResult bindingResult,
                         Model model,
                         RedirectAttributes redirectAttributes) {
        if (bindingResult.hasErrors()) {
            model.addAttribute("formTitle", "编辑无人机");
            return "drones/form";
        }
        droneService.update(drone);
        redirectAttributes.addFlashAttribute("msg", "已更新，AI 已刷新规格属性");
        return "redirect:/drones";
    }

    /**
     * 删除。
     *
     * @param id                 主键
     * @param redirectAttributes flash
     * @return 重定向
     */
    @PostMapping("/delete/{id}")
    public String delete(@PathVariable("id") Long id, RedirectAttributes redirectAttributes) {
        droneService.delete(id);
        redirectAttributes.addFlashAttribute("msg", "已删除");
        return "redirect:/drones";
    }
}
