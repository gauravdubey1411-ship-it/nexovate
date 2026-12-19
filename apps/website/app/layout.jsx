import ControlAnnouncement from './control-center.jsx';
import './globals.css';
export const metadata={title:'NEXOVATE — Beyond Innovation',description:'Independent digital development studio. Websites, applications and custom software.',icons:{icon:[{url:'/icon.svg?v=ember2',type:'image/svg+xml',sizes:'any'}],shortcut:'/icon.svg?v=ember2'}};
export default function Layout({children}){return <html lang="en"><body>{children}<ControlAnnouncement/></body></html>}