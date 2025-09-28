package com.example.medicalcenterproject.domain.web;

import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.servlet.ModelAndView;

@Controller
public class ChatPageController extends BaseController
{
    @GetMapping("/chat-assistent")
    public ModelAndView chatPage(ModelAndView mav) {
        return super.view("chat-assistent", mav);
    }

}
