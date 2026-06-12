import ReactDOM from 'react-dom/client';
import { Provider } from 'react-redux';
import { RouterProvider } from 'react-router-dom';
import { router } from '@/router';
import { store } from '@/store';
import { ThemeProvider } from '@/context/ThemeContext';
import './index.css';

function App() {
  return (
    <Provider store={store}>
      <ThemeProvider>
        <RouterProvider router={router} />
      </ThemeProvider>
    </Provider>
  );
}

ReactDOM.createRoot(document.getElementById('root')!).render(<App />);
