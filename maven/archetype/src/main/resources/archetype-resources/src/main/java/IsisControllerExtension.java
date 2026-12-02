#set( $symbol_pound = '#' )
#set( $symbol_dollar = '$' )
#set( $symbol_escape = '\' )
package ${package};

import com.teratech.extensions.impl.AbstractControllerExtensionPoint;
import org.pf4j.Extension;
import org.springframework.context.ApplicationContext;
import org.springframework.stereotype.Component;

@Component
@Extension
public class IsisControllerExtension extends AbstractControllerExtensionPoint {



    private final ApplicationContext applicationContext;

    /**
     *
     * @param applicationContext
     */
    public IsisControllerExtension(ApplicationContext applicationContext) {
        this.applicationContext = applicationContext;
    }

    /**
     * @return the current plugin name
     */
    @Override
    public String plugin() {
        return "";
    }

    /**
     * Return the spring application context
     *
     * @return
     */
    @Override
    public ApplicationContext getContext() {
        return applicationContext;
    }
}
