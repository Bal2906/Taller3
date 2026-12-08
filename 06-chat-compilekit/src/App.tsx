import { CopilotChat, HttpAgent, CopilotKitProvider } from '@copilotkit/react-core/v2';
import "@copilotkit/react-core/v2/styles.css";

const agent = new HttpAgent({url: "http://localhost:8090/agent"});

const LABELS_ES ={
    chatInputPlaceholder: "Escribe tu mensaje...",
    welcomeMessageText: "Hola, ¿en qué puedo ayudarte?",
    chatDisclaimerText: "Este chat es solo para fines de demostración. No compartas información sensible.",
    modalHeaderTitle: "Acerca de este chat",
}

function App() {

  return (
    <>
        <CopilotKitProvider selfManagedAgents={{default: agent}}>
            <CopilotChat labels={LABELS_ES} />
        </CopilotKitProvider>
    </>
  )
}

export default App
