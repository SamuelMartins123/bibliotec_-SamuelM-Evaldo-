
package br.escola.bibliotec.bibliotec_.Samuelm_Evaldo.controller.web;
import br.escola.bibliotec.bibliotec_.Samuelm_Evaldo.exception.RegraNegocioException;
import br.escola.bibliotec.bibliotec_.Samuelm_Evaldo.model.Leitor;
import br.escola.bibliotec.bibliotec_.Samuelm_Evaldo.model.TipoLeitor;
import br.escola.bibliotec.bibliotec_.Samuelm_Evaldo.service.LeitorService;
import jakarta.validation.Valid;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

@Controller
@RequestMapping("/leitores")
public class LeitorController {

    private final LeitorService leitorService;

    public LeitorController(LeitorService leitorService) {
        this.leitorService = leitorService;
    }

    @GetMapping
    public String listar(
            @RequestParam(required = false) String nome,
            @RequestParam(required = false) TipoLeitor tipo,
            Model model) {

        var leitores = leitorService.listarTodos();

        if (nome != null && !nome.isBlank()) {
            leitores = leitores.stream()
                    .filter(leitor -> leitor.getNome()
                            .toLowerCase()
                            .contains(nome.trim().toLowerCase()))
                    .toList();
        }

        if (tipo != null) {
            leitores = leitores.stream()
                    .filter(leitor -> leitor.getTipo() == tipo)
                    .toList();
        }

        model.addAttribute("leitores", leitores);
        model.addAttribute("nome", nome);
        model.addAttribute("tipoSelecionado", tipo);
        model.addAttribute("tiposLeitor", TipoLeitor.values());

        return "leitores/lista";
    }

    @GetMapping("/novo")
    public String novo(Model model) {
        model.addAttribute("leitor", new Leitor());
        model.addAttribute("tiposLeitor", TipoLeitor.values());

        return "leitores/form";
    }

    @PostMapping
    public String salvar(
            @Valid @ModelAttribute("leitor") Leitor leitor,
            BindingResult resultado,
            Model model,
            RedirectAttributes redirectAttributes) {

        if (resultado.hasErrors()) {
            model.addAttribute("tiposLeitor", TipoLeitor.values());
            return "leitores/form";
        }

        try {
            leitorService.salvar(leitor);
        } catch (IllegalArgumentException e) {
            resultado.rejectValue("matricula", "matricula.duplicada", e.getMessage());
            model.addAttribute("tiposLeitor", TipoLeitor.values());
            return "leitores/form";
        }

        redirectAttributes.addFlashAttribute(
                "mensagem", "Leitor salvo com sucesso!");

        return "redirect:/leitores";
    }

    @GetMapping("/{id}/editar")
    public String editar(@PathVariable Long id, Model model) {
        model.addAttribute("leitor", leitorService.buscarPorId(id));
        model.addAttribute("tiposLeitor", TipoLeitor.values());

        return "leitores/form";
    }

    @PostMapping("/{id}/excluir")
    public String excluir(
            @PathVariable Long id,
            RedirectAttributes redirectAttributes) {

        try {
            leitorService.excluir(id);

            redirectAttributes.addFlashAttribute(
                    "mensagem", "Leitor excluído com sucesso!");

        } catch (RegraNegocioException ex) {

            redirectAttributes.addFlashAttribute(
                    "erro", ex.getMessage());
        }

        return "redirect:/leitores";
    }
}
