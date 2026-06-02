/**
 * main.jsx - Application Entry Point
 *
 * This is where React "mounts" into the HTML page.
 * React.StrictMode enables extra development warnings.
 */
import React from 'react'
import ReactDOM from 'react-dom/client'
import App from './App.jsx'
import './index.css'

// Find the <div id="root"> in index.html and render our app there
ReactDOM.createRoot(document.getElementById('root')).render(
  <React.StrictMode>
    <App />
  </React.StrictMode>,
)
