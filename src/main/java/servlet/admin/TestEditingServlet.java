package servlet.admin;

import entity.Test;
import jakarta.servlet.ServletConfig;
import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import service.impl.TestServiceImpl;
import servlet.BaseServlet;
import util.WebConstants;

import java.io.IOException;
import java.util.UUID;

@WebServlet(urlPatterns = WebConstants.URL_TEST_EDIT)
public class TestEditingServlet extends BaseServlet {
    private TestServiceImpl testServiceImpl;

    @Override
    public void init(ServletConfig config) {
        testServiceImpl = (TestServiceImpl) config.getServletContext().getAttribute(WebConstants.TEST_SERVICE);
    }

    @Override
    protected void doGet(HttpServletRequest req, HttpServletResponse resp) throws IOException, ServletException {
        try {
            setAttributesForTestEditPage(req);
            req.getRequestDispatcher(WebConstants.PATH_TEST_EDIT).forward(req, resp);
        } catch (Exception e) {
            logger.error("Error loading test edit page for user: {}", getUser(req).getId(), e);
            resp.sendError(HttpServletResponse.SC_INTERNAL_SERVER_ERROR, "Unable to load edit page");
        }
    }

    private void setAttributesForTestEditPage(HttpServletRequest req) {
        UUID testId = UUID.fromString(req.getParameter("testId"));
        Test test = testServiceImpl.findById(testId).get();
        req.setAttribute("test", test);


    }

    @Override
    protected void doPut(HttpServletRequest req, HttpServletResponse resp) throws IOException {
        String idParam = req.getParameter("testId");
        String name = req.getParameter("testName");
        String topic = req.getParameter("testTopic");

        if (idParam == null || name == null || topic == null) {
            resp.sendError(HttpServletResponse.SC_BAD_REQUEST, "Missing parameters");
            return;
        }

        try {
            UUID testId = UUID.fromString(idParam);
            Test test = testServiceImpl.findById(testId).get();
            if (test == null) {
                resp.sendError(HttpServletResponse.SC_NOT_FOUND, "Test not found");
                return;
            }

            test.setName(name);
            test.setTopic(topic);

            // тут можно обновлять и вопросы, если они приходят в форме
            // (parse parameters -> update questions)

            testServiceImpl.save(test);

            resp.sendRedirect(req.getContextPath() + "/secure/admin/testManage");
        } catch (IllegalArgumentException e) {
            resp.sendError(HttpServletResponse.SC_BAD_REQUEST, "Invalid UUID");
        } catch (Exception e) {
            logger.error("Error updating test {} by user {}", idParam, getUser(req).getId(), e);
            resp.sendError(HttpServletResponse.SC_INTERNAL_SERVER_ERROR, "Unable to update test");
        }
    }
}
